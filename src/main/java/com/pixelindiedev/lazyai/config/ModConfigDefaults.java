package com.pixelindiedev.lazyai.config;

// LazyAI
// Copyright (c) 2025 PixelIndieDev
//
// Licensed under the GNU GENERAL PUBLIC LICENSE
// See the LICENSE file in the project root for full license information.

import com.pixelindiedev.lazyai.enums.DistanceScalingTypeEnum;
import com.pixelindiedev.lazyai.enums.OptimizationTypeEnum;
import com.pixelindiedev.lazyai.enums.TemptDelayEnum;

public final class ModConfigDefaults {
    public static final DistanceScalingTypeEnum DEFAULT_DISTANCE_SCALING = DistanceScalingTypeEnum.MEDIUM;
    public static final OptimizationTypeEnum DEFAULT_AI_OPTIMIZATION_TYPE = OptimizationTypeEnum.DYNAMIC;
    //    Distance in squared blocks
    //    distance is based on simulation distance
    public static final int DEFAULT_BLOCK_DISTANCE_CLOSE = 64;
    public static final int DEFAULT_BLOCK_DISTANCE_FAR = 196;
    public static final TemptDelayEnum DEFAULT_TEMPT_DELAY = TemptDelayEnum.LOW;
    public static final boolean DEFAULT_DISABLE_ZOMBIE_EGG_STOMPING = false;
    public static final boolean DEFAULT_ENABLE_VANILLA_MOB_TICKING = false;

    private ModConfigDefaults() {
        // prevent being initialized (error on "new ...")
    }
}
