package com.pixelindiedev.lazyai.config.integration;

// LazyAI
// Copyright (c) 2025 PixelIndieDev
//
// Licensed under the GNU GENERAL PUBLIC LICENSE
// See the LICENSE file in the project root for full license information.

import com.pixelindiedev.lazyai.LazyAiMod;
import com.pixelindiedev.lazyai.enums.DistanceScalingTypeEnum;
import com.pixelindiedev.lazyai.enums.OptimizationTypeEnum;
import com.pixelindiedev.lazyai.enums.TemptDelayEnum;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public class LazyAiConfigScreen extends Screen {
    private final Screen parent;

    protected LazyAiConfigScreen(Screen parent) {
        super(Component.literal("Lazy AI Config"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        int y = height / 4;

        addRenderableWidget(Button.builder(Component.literal("AI Optimization Type: " + LazyAiMod.config.aiOptimizationType), (btn) ->
        {
            OptimizationTypeEnum[] values = OptimizationTypeEnum.values();
            int next = (LazyAiMod.config.aiOptimizationType.ordinal() + 1) % values.length;
            LazyAiMod.config.aiOptimizationType = values[next];
            btn.setMessage(Component.literal("AI Optimization Type: " + LazyAiMod.config.aiOptimizationType));
            LazyAiMod.config.save();
        }).bounds(width / 2 - 100, y, 200, 20).build());

        y += 25;

        addRenderableWidget(Button.builder(Component.literal("Distance Scaling: " + LazyAiMod.config.distanceScaling), (btn) ->
        {
            DistanceScalingTypeEnum[] values = DistanceScalingTypeEnum.values();
            int next = (LazyAiMod.config.distanceScaling.ordinal() + 1) % values.length;
            LazyAiMod.config.distanceScaling = values[next];
            LazyAiMod.updateDistanceValues();

            btn.setMessage(Component.literal("Distance Scaling: " + LazyAiMod.config.distanceScaling));
            LazyAiMod.config.save();
        }).bounds(width / 2 - 100, y, 200, 20).build());

        y += 25;

        addRenderableWidget(Button.builder(Component.literal("Mob Tempting Delay: " + LazyAiMod.config.temptDelay), (btn) ->
        {
            TemptDelayEnum[] values = TemptDelayEnum.values();
            int next = (LazyAiMod.config.temptDelay.ordinal() + 1) % values.length;
            LazyAiMod.config.temptDelay = values[next];
            btn.setMessage(Component.literal("Mob Tempting Delay: " + LazyAiMod.config.temptDelay));
            LazyAiMod.config.save();
        }).bounds(width / 2 - 100, y, 200, 20).build());

        y += 25;

        addRenderableWidget(Button.builder(Component.literal("Disable Zombie Egg Stomping: " + LazyAiMod.config.disableZombieEggStomping), (btn) ->
        {
            LazyAiMod.config.disableZombieEggStomping = !LazyAiMod.config.disableZombieEggStomping;
            btn.setMessage(Component.literal("Disable Zombie Egg Stomping: " + LazyAiMod.config.disableZombieEggStomping));
            LazyAiMod.config.save();
        }).bounds(width / 2 - 100, y, 200, 20).build());

        y += 25;

        addRenderableWidget(Button.builder(Component.literal("Enable Vanilla Mob Ticking: " + LazyAiMod.config.enableVanillaMobTicking), (btn) ->
        {
            LazyAiMod.config.enableVanillaMobTicking = !LazyAiMod.config.enableVanillaMobTicking;
            btn.setMessage(Component.literal("Enable Vanilla Mob Ticking: " + LazyAiMod.config.enableVanillaMobTicking));
            LazyAiMod.config.save();
        }).bounds(width / 2 - 100, y, 200, 20).build());

        y += 30;

        addRenderableWidget(Button.builder(Component.literal("Done"), (btn) -> Minecraft.getInstance().setScreenAndShow(parent)).bounds(width / 2 - 100, y, 200, 20).build());
    }

    @Override
    public void onClose() {
        LazyAiMod.config.save();
        assert minecraft != null;
        minecraft.setScreenAndShow(parent);
    }
}
