package com.pixelindiedev.lazyai.enums;

// LazyAI
// Copyright (c) 2025 PixelIndieDev
//
// Licensed under the GNU GENERAL PUBLIC LICENSE
// See the LICENSE file in the project root for full license information.

import com.google.gson.annotations.SerializedName;

public enum DistanceScalingTypeEnum {
    @SerializedName("Close") CLOSE("Close"),
    @SerializedName("Medium") MEDIUM("Medium"),
    @SerializedName("Far") FAR("Far");

    private final String configName;

    DistanceScalingTypeEnum(String configName) {
        this.configName = configName;
    }

    @Override
    public String toString() {
        return configName;
    }
}
