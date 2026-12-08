package com.pixelindiedev.lazyai.mixin.goals.movement;

// LazyAI
// Copyright (c) 2025 PixelIndieDev
//
// Licensed under the GNU GENERAL PUBLIC LICENSE
// See the LICENSE file in the project root for full license information.

import com.pixelindiedev.lazyai.LazyAiMod;
import com.pixelindiedev.lazyai.helpers.CooldownHelper;
import com.pixelindiedev.lazyai.records.complex.CooldownTableRecord;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.RemoveBlockGoal;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = RemoveBlockGoal.class, priority = 1001)
public class DestroyEggGoalMixin {
    @Unique
    private static final CooldownTableRecord cooldownTable = new CooldownTableRecord(
            new int[]{40, 100, 200}, // Cooldowns from close to far, in ticks
            new int[]{60, 150, 300},
            new int[]{5, 15, 50}
    );
    @Final
    @Unique
    private final CooldownHelper localCooldownHelper = new CooldownHelper(cooldownTable);
    @Final
    @Shadow
    private Mob removerMob;

    @Inject(method = "canUse", at = @At("HEAD"), cancellable = true)
    private void throttleEggCheck(CallbackInfoReturnable<Boolean> cir) {
        if (LazyAiMod.isZombieEggStompingDisabled()) {
            cir.setReturnValue(false);
            return;
        }

        if (localCooldownHelper.shouldThrottle(removerMob)) cir.setReturnValue(false);
    }
}
