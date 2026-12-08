package com.pixelindiedev.lazyai.helpers;

import com.pixelindiedev.lazyai.LazyAiMod;
import com.pixelindiedev.lazyai.enums.DistanceTypeEnum;
import com.pixelindiedev.lazyai.enums.OptimizationTypeEnum;
import com.pixelindiedev.lazyai.records.complex.CooldownTableRecord;
import net.minecraft.world.entity.Mob;

import static java.lang.Math.clamp;

public final class CooldownHelper {
    private final CooldownTableRecord cooldownTable;

    private OptimizationTypeEnum cachedOptiType;
    private int[] cachedCooldownList;

    private int cooldown = 0;
    private DistanceTypeEnum previousDistanceType = DistanceTypeEnum.FAR_RANGE;

    private int nextAllowedTick = Integer.MIN_VALUE;

    public CooldownHelper(CooldownTableRecord cooldownTable) {
        this.cooldownTable = cooldownTable;
    }

    public boolean shouldThrottle(Mob mob) {
        final DistanceTypeEnum newDistanceType = LazyAiMod.getDistance(mob);
        final int[] cooldownList = getCurrentCooldownList();

        if (newDistanceType != previousDistanceType) {
            final int target = cooldownList[newDistanceType.ordinal()];
            final int prevTarget = cooldownList[previousDistanceType.ordinal()];
            cooldown = clamp(target - (prevTarget - cooldown), 0, target);
            previousDistanceType = newDistanceType;
            if (cooldown > 0) {
                cooldown--;
                return true;
            }
            cooldown = target;
            return false;
        }

        if (cooldown > 0) {
            cooldown--;
            return true;
        }

        cooldown = cooldownList[newDistanceType.ordinal()];
        return false;
    }

    public boolean canTick(int tickCount, int entityId) {
        return canTick(tickCount, entityId, (byte) 2);
    }

    // entityid gets used for the offset
    public boolean canTick(int tickCount, int entityId, byte elementNumber) {
        final int[] cooldownList = getCurrentCooldownList();
        final int period = cooldownList[elementNumber];

        if (nextAllowedTick == Integer.MIN_VALUE) {
            final int rem = (tickCount + entityId) % period;
            nextAllowedTick = tickCount + (rem == 0 ? 0 : period - rem);
        }

        if (tickCount < nextAllowedTick) return false;
        nextAllowedTick = tickCount + period;
        return true;
    }

    public int[] getCurrentCooldownList() {
        final int[] cooldownsNoNeed = cooldownTable.cooldownsNoNeed();
        if (cooldownsNoNeed != null && LazyAiMod.userHasNoNeed) {
            return cooldownsNoNeed;
        }

        final OptimizationTypeEnum current = LazyAiMod.getOptimizationType();
        if (current != cachedOptiType) {
            cachedOptiType = current;
            cachedCooldownList = switch (current) {
                case MINIMAL -> cooldownTable.cooldownsMinimal();
                case AGGRESSIVE -> cooldownTable.cooldownsAggressive();
                case null, default -> cooldownTable.cooldowns();
            };
        }
        return cachedCooldownList;
    }
}
