package com.pixelindiedev.lazyai.enums;

// LazyAI
// Copyright (c) 2025 PixelIndieDev
//
// Licensed under the GNU GENERAL PUBLIC LICENSE
// See the LICENSE file in the project root for full license information.

import com.google.gson.annotations.SerializedName;

public enum OptimizationTypeEnum {
    @SerializedName("Minimal") MINIMAL("Minimal"),
    @SerializedName("Moderate") MODERATE("Moderate"),
    @SerializedName("Agressive") AGGRESSIVE("Agressive"),
    @SerializedName("Dynamic") DYNAMIC("Dynamic");

    private final String configName;

    OptimizationTypeEnum(String configName) {
        this.configName = configName;
    }

    @Override
    public String toString() {
        return configName;
    }
}
