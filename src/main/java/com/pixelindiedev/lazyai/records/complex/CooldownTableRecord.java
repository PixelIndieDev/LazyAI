package com.pixelindiedev.lazyai.records.complex;

import net.minecraft.util.Mth;

import static com.pixelindiedev.lazyai.LazyAiMod.SERVER_TPS_NO_NEED_MULTIPLIER;

public record CooldownTableRecord(int[] cooldowns, int[] cooldownsAggressive, int[] cooldownsMinimal, int[] cooldownsNoNeed) {
    public CooldownTableRecord(int[] cooldowns, int[] cooldownsAggressive, int[] cooldownsMinimal) {
        final int[] cooldownsNoNeed = new int[cooldownsMinimal.length];
        for (int i = 0; i < cooldownsMinimal.length; i++) cooldownsNoNeed[i] = Math.max(Mth.floor(cooldownsMinimal[i] * SERVER_TPS_NO_NEED_MULTIPLIER), 1);
        this(cooldowns, cooldownsAggressive, cooldownsMinimal, cooldownsNoNeed);
    }
}
