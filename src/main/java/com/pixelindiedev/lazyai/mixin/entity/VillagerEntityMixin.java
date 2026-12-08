package com.pixelindiedev.lazyai.mixin.entity;

// LazyAI
// Copyright (c) 2025 PixelIndieDev
//
// Licensed under the GNU GENERAL PUBLIC LICENSE
// See the LICENSE file in the project root for full license information.

import com.pixelindiedev.lazyai.LazyAiMod;
import com.pixelindiedev.lazyai.helpers.CooldownHelper;
import com.pixelindiedev.lazyai.interfaces.VillagerCacheAccessor;
import com.pixelindiedev.lazyai.mixin.integration.VillagerEntityAccessor;
import com.pixelindiedev.lazyai.records.complex.CooldownTableRecord;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.village.ReputationEventType;
import net.minecraft.world.entity.npc.villager.AbstractVillager;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.entity.npc.villager.VillagerProfession;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import static com.pixelindiedev.lazyai.helpers.BlockCollisionChecker.hasSolidCollision;

@Mixin(Villager.class)
public abstract class VillagerEntityMixin extends AbstractVillager implements VillagerCacheAccessor {
    @Unique
    private static final CooldownTableRecord cooldownTable = new CooldownTableRecord(
            new int[]{50, 90, 150}, // Cooldowns from close to far, in ticks
            new int[]{70, 115, 250},
            new int[]{30, 70, 110},
            null
    );
    @Final
    @Unique
    private final CooldownHelper localCooldownHelper = new CooldownHelper(cooldownTable);
    @Unique
    private final Long2ObjectOpenHashMap<Boolean> cachedBlockPos = new Long2ObjectOpenHashMap<>(9);
    @Unique
    private static final Direction[] directionsDirections = {Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST};
    @Unique
    private final BlockPos.MutableBlockPos reusableSide = new BlockPos.MutableBlockPos();
    @Unique
    private Villager villager;
    @Unique
    private boolean isInTradingHall;
    @Unique
    private boolean shouldRefreshTradingHall;
    @Unique
    private BlockPos lastStandingLocation = BlockPos.ZERO;
    @Unique
    private Holder<VillagerProfession> cachedProfessionEntry;
    @Unique
    private ResourceKey<VillagerProfession> cachedProfessionKey;

    public VillagerEntityMixin(EntityType<? extends AbstractVillager> type, Level level) {
        super(type, level);
    }

    @Inject(method = "<init>", at = @At("RETURN"))
    private void captureMob(EntityType<?> entityType, Level level, CallbackInfo ci) {
        villager = (Villager) (Object) this;
        isInTradingHall = false;
        shouldRefreshTradingHall = false;
        cachedProfessionEntry = null;
        cachedProfessionKey = null;
    }

    @Override
    public void lazy_ai$invalidateBlockCache(BlockPos pos) {
        if (cachedBlockPos.remove(pos.asLong()) != null) shouldRefreshTradingHall = true;
    }

    @Inject(method = "customServerAiStep", at = @At("HEAD"), cancellable = true)
    private void skipIdleTradingHallTick(ServerLevel world, CallbackInfo ci) {
        if (villager == null || !villager.isAlive() || villager.isBaby() || villager.isPanicking()) return;
        if (!isInTradingCell(villager)) return;

        final ResourceKey<VillagerProfession> villagerProfession = getCachedProfession();
        if (villagerProfession == VillagerProfession.NONE || villagerProfession == VillagerProfession.NITWIT) return;

        if (villager.isTrading()) {
            if (villager.getVillagerData().profession().is(VillagerProfession.NONE)) stopTrading();
            return;
        }

        if (((villager.tickCount + villager.getId()) & 31) != 0) {
            final VillagerEntityAccessor accessor = (VillagerEntityAccessor) villager;

            final Player lastCustomer = accessor.getLastCustomer();
            if (lastCustomer != null) {
                world.onReputationEvent(ReputationEventType.TRADE, lastCustomer, villager);
                world.broadcastEntityEvent(villager, (byte) 14);
                accessor.setLastCustomer(null);
            }

            ci.cancel();
        }
    }

    @Unique
    private boolean isInTradingCell(Villager villager) {
        final byte distanceOrdinal = (byte) LazyAiMod.getDistance(villager).ordinal();
        if (!localCooldownHelper.canTick(villager.tickCount, villager.getId(), distanceOrdinal))
            return isInTradingHall;

        final BlockPos center = villager.blockPosition();
        final boolean hasMoved = !lastStandingLocation.equals(center);
        //if block was changed near, or villager is no longer standing in the same spot
        if (shouldRefreshTradingHall || hasMoved) {
            if (hasMoved) cachedBlockPos.clear();
            shouldRefreshTradingHall = false;
            lastStandingLocation = center;

            final Level world = villager.level();

            int fullyBlockedDirections = 0;
            int halfBlockedDirections = 0;
            for (Direction direction : directionsDirections) {
                reusableSide.setWithOffset(center, direction);
                boolean baseSolid = getCachedSolidBlock(world, reusableSide);
                reusableSide.move(Direction.UP);
                boolean upperSolid = getCachedSolidBlock(world, reusableSide);

                if (baseSolid) {
                    if (upperSolid) fullyBlockedDirections++;
                    else halfBlockedDirections++;
                } else {
                    if (upperSolid) fullyBlockedDirections++;
                    else return isInTradingHall = false; //open wall found
                }
            }

            //fully closed off
            if (fullyBlockedDirections >= 4) return isInTradingHall = true;

            if (halfBlockedDirections > 0) {
                //check ceiling, if villager can jump to get out of hole
                reusableSide.set(center).move(Direction.UP, 2);
                return isInTradingHall = getCachedSolidBlock(world, reusableSide);
            }

            //should not reach this, but just in case
            return isInTradingHall = false;
        }

        //trading hall check does not need to refresh, so return the saved value
        return isInTradingHall;
    }

    @Unique
    private ResourceKey<VillagerProfession> getCachedProfession() {
        final Holder<VillagerProfession> current = villager.getVillagerData().profession();
        if (current != cachedProfessionEntry) {
            cachedProfessionEntry = current;
            cachedProfessionKey = current.unwrapKey().orElseThrow();
        }
        return cachedProfessionKey;
    }

    @Unique
    private boolean getCachedSolidBlock(Level world, BlockPos pos) {
        final long key = pos.asLong();
        final Boolean cached = cachedBlockPos.get(key);
        if (cached != null) return cached;
        final BlockState state = world.getBlockState(pos);
        final Boolean isSolid = hasSolidCollision(state);
        cachedBlockPos.put(key, isSolid);
        return isSolid;
    }
}