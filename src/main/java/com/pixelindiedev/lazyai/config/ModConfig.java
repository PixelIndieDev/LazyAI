package com.pixelindiedev.lazyai.config;

// LazyAI
// Copyright (c) 2025 PixelIndieDev
//
// Licensed under the GNU GENERAL PUBLIC LICENSE
// See the LICENSE file in the project root for full license information.

import com.google.gson.*;
import com.google.gson.annotations.SerializedName;
import com.pixelindiedev.lazyai.enums.DistanceScalingTypeEnum;
import com.pixelindiedev.lazyai.enums.OptimizationTypeEnum;
import com.pixelindiedev.lazyai.enums.TemptDelayEnum;
import net.fabricmc.loader.api.FabricLoader;

import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;

import static com.pixelindiedev.lazyai.helpers.LoggerHolder.modLogger;

public class ModConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final String FILE_NAME = "lazy-ai.json";
    public static final File CONFIG_FILE = new File(FabricLoader.getInstance().getConfigDir().toFile(), FILE_NAME);
    @SerializedName("_comment_DistanceScaling")
    private final String commentDistanceScaling = "This setting controls what % range of your simulation distance is considered close and far range";
    @SerializedName("_comment_AIOptimizationType")
    private final String commentAIOptimizationType = "This settings controls how aggressive the optimizations should be";
    @SerializedName("_comment_TemptDelay")
    private final String commentTemptDelay = "This setting controls how much delay animals have to being tempted by an item";
    @SerializedName("_comment_DisableZombieEggStomping")
    private final String commentDisableZombieEggStomping = "This setting controls the prevention of zombies wanting to destroy turtle eggs";
    @SerializedName("_comment_EnableVanillaMobTicking")
    private final String commentEnableVanillaMobTicking = "This setting controls if distant mobs should tick the same as in a unmodded (vanilla) game. Enabling this reduces the mod's TPS-boosting effect on your game, but can fix mob ticking issues.";
    @SerializedName("DistanceScaling")
    public DistanceScalingTypeEnum distanceScaling = ModConfigDefaults.DEFAULT_DISTANCE_SCALING;
    @SerializedName("AIOptimizationType")
    public OptimizationTypeEnum aiOptimizationType = ModConfigDefaults.DEFAULT_AI_OPTIMIZATION_TYPE;
    @SerializedName("TemptDelay")
    public TemptDelayEnum temptDelay = ModConfigDefaults.DEFAULT_TEMPT_DELAY;
    @SerializedName("DisableZombieEggStomping")
    public boolean disableZombieEggStomping = ModConfigDefaults.DEFAULT_DISABLE_ZOMBIE_EGG_STOMPING;
    @SerializedName("EnableVanillaMobTicking")
    public boolean enableVanillaMobTicking = ModConfigDefaults.DEFAULT_ENABLE_VANILLA_MOB_TICKING;
    public transient long lastModified = 0L;

    // LazyAI
    // Copyright (c) 2025 PixelIndieDev
    //
    // Licensed under the GNU GENERAL PUBLIC LICENSE
    // See the LICENSE file in the project root for full license information.

    public static ModConfig load() {
        ModConfig config = new ModConfig();
        JsonObject obj = new JsonObject();
        boolean changed = false;

        if (CONFIG_FILE.exists()) {
            try (FileReader reader = new FileReader(CONFIG_FILE)) {
                JsonElement element = JsonParser.parseReader(reader);
                if (element.isJsonObject()) obj = element.getAsJsonObject();
            } catch (IOException e) {
                modLogger.error("Failed to read config, restoring defaults.", e);
                config = new ModConfig();
            }
        } else {
            modLogger.warn("Config file not found, creating a new one.");
            config = new ModConfig();
            changed = true;
        }

        // Check for missing options
        if (!obj.has("DistanceScaling")) {
            var value = ModConfigDefaults.DEFAULT_DISTANCE_SCALING.toString();
            modLogger.warn("Missing option 'DistanceScaling', adding default (" + value + ").");
            obj.addProperty("DistanceScaling", value);
            obj.addProperty("_comment_DistanceScaling", config.commentDistanceScaling);
            changed = true;
        }
        if (!obj.has("AIOptimizationType")) {
            var value = ModConfigDefaults.DEFAULT_AI_OPTIMIZATION_TYPE.toString();
            modLogger.warn("Missing option 'AIOptimizationType', adding default (" + value + ").");
            obj.addProperty("AIOptimizationType", value);
            obj.addProperty("_comment_AIOptimizationType", config.commentAIOptimizationType);
            changed = true;
        }
        if (!obj.has("TemptDelay")) {
            var value = ModConfigDefaults.DEFAULT_TEMPT_DELAY.toString();
            modLogger.warn("Missing option 'TemptDelay', adding default (" + value + ").");
            obj.addProperty("TemptDelay", value);
            obj.addProperty("_comment_TemptDelay", config.commentTemptDelay);
            changed = true;
        }
        if (!obj.has("DisableZombieEggStomping")) {
            var value = ModConfigDefaults.DEFAULT_DISABLE_ZOMBIE_EGG_STOMPING;
            modLogger.warn("Missing option 'DisableZombieEggStomping', adding default (" + value + ").");
            obj.addProperty("DisableZombieEggStomping", value);
            obj.addProperty("_comment_DisableZombieEggStomping", config.commentDisableZombieEggStomping);
            changed = true;
        }
        if (!obj.has("EnableVanillaMobTicking")) {
            var value = ModConfigDefaults.DEFAULT_ENABLE_VANILLA_MOB_TICKING;
            modLogger.warn("Missing option 'EnableVanillaMobTicking', adding default (" + value + ").");
            obj.addProperty("EnableVanillaMobTicking", value);
            obj.addProperty("_comment_EnableVanillaMobTicking", config.commentEnableVanillaMobTicking);
            changed = true;
        }

        config = GSON.fromJson(obj, ModConfig.class);

        //Null check
        if (config.distanceScaling == null) {
            var value = ModConfigDefaults.DEFAULT_DISTANCE_SCALING;
            modLogger.warn("Invalid DistanceScaling value in config, using default (" + value + ").");
            config.distanceScaling = value;
            changed = true;
        }
        if (config.aiOptimizationType == null) {
            var value = ModConfigDefaults.DEFAULT_AI_OPTIMIZATION_TYPE;
            modLogger.warn("Invalid AIOptimizationType value in config, using default (" + value + ").");
            config.aiOptimizationType = value;
            changed = true;
        }
        if (config.temptDelay == null) {
            var value = ModConfigDefaults.DEFAULT_TEMPT_DELAY;
            modLogger.warn("Invalid TemptDelay value, using default (" + value + ").");
            config.temptDelay = value;
            changed = true;
        }

        if (changed) {
            config.save();
            config.lastModified = CONFIG_FILE.lastModified();
        }
        return config;
    }

    public void save() {
        try (FileWriter writer = new FileWriter(CONFIG_FILE)) {
            GSON.toJson(this, writer);
        } catch (IOException e) {
            modLogger.error("Failed to save config:", e);
        }
        lastModified = CONFIG_FILE.lastModified();
    }

    public boolean hasExternalChange() {
        final long fileLastModified = CONFIG_FILE.lastModified();
        return fileLastModified != 0L && fileLastModified != lastModified;
    }

    private int getMultiplierUsingDistanceScaling(int mediumDistanceValue) {
        return switch (distanceScaling) {
            case CLOSE -> (mediumDistanceValue * 2);
            case FAR -> (mediumDistanceValue / 2);
            case null, default -> mediumDistanceValue;
        };
    }

    public int getBlockDistanceCloseMultiplier() {
        return getMultiplierUsingDistanceScaling(10);
    }

    public int getBlockDistanceFarMultiplier() {
        return getMultiplierUsingDistanceScaling(5);
    }
}
