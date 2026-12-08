package com.pixelindiedev.lazyai.mixin;

// LazyAI
// Copyright (c) 2025 PixelIndieDev
//
// Licensed under the GNU GENERAL PUBLIC LICENSE
// See the LICENSE file in the project root for full license information.

import com.pixelindiedev.lazyai.enums.CriticalTPSModeEnum;
import com.pixelindiedev.lazyai.enums.EntityCategoryEnum;
import com.pixelindiedev.lazyai.helpers.CooldownHelper;
import com.pixelindiedev.lazyai.records.complex.CooldownTableRecord;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import static com.pixelindiedev.lazyai.LazyAiMod.criticalTPSMode;
import static com.pixelindiedev.lazyai.LazyAiMod.getMobEntity;
import static com.pixelindiedev.lazyai.helpers.EntityClassificationHelper.getEntityCategory;
import static com.pixelindiedev.lazyai.helpers.ThrottleHelper.shouldThrottlePushing;

@Mixin(LivingEntity.class)
public abstract class MobPushingMixin {
    @Unique
    private static final CooldownTableRecord cooldownTable = new CooldownTableRecord(
            new int[]{5, 10, 15}, // Cooldowns from close to far, in ticks
            new int[]{10, 15, 25},
            new int[]{2, 6, 10}
    );
    @Final
    @Unique
    private final CooldownHelper localCooldownHelper = new CooldownHelper(cooldownTable);
    @Unique
    private EntityCategoryEnum cachedCategory;

    @Unique
    private int waitingForCramming;

    @Unique
    private Mob mob;

    @Inject(method = "<init>", at = @At("RETURN"))
    private void captureMob(EntityType<?> type, Level world, CallbackInfo ci) {
        this.mob = getMobEntity((LivingEntity) (Object) this);
        cachedCategory = getEntityCategory(BuiltInRegistries.ENTITY_TYPE.getResourceKey(type).orElseThrow());
        waitingForCramming = 0;
    }

    @Inject(method = "push(Lnet/minecraft/world/entity/Entity;)V", at = @At("HEAD"), cancellable = true)
    private void throttlePush(Entity other, CallbackInfo ci) {
        var shouldResult = shouldThrottlePushing(cachedCategory, mob, waitingForCramming);
        if (shouldResult.shouldThrottle()) ci.cancel();
        waitingForCramming = shouldResult.newWaitingForCramming();

        if (criticalTPSMode.ordinal() > CriticalTPSModeEnum.MODERATE.ordinal()) {
            ci.cancel();
            return;
        }
        if (mob != null && localCooldownHelper.shouldThrottle(mob)) ci.cancel();
    }
}
