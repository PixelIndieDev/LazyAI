package com.pixelindiedev.lazyai.enums;

import com.google.gson.annotations.SerializedName;

public enum TemptDelayEnum {
    @SerializedName("Immediate") IMMEDIATE("Immediate"),
    @SerializedName("Low") LOW("Low"),
    @SerializedName("Medium") MEDIUM("Medium"),
    @SerializedName("Vanilla") VANILLA("Vanilla");

    private final String configName;

    TemptDelayEnum(String configName) {
        this.configName = configName;
    }

    @Override
    public String toString() {
        return configName;
    }
}
