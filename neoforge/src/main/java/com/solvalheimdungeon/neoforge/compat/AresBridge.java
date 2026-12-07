package com.solvalheimdungeon.neoforge.compat;

import com.super_awesome_baby.ares_hud.client.config.HudConfig;

// Keep Ares HUD imports isolated here so this class only loads when ares_hud is present
public final class AresBridge {
    private AresBridge() {}

    public static boolean drawsFood() {
        return HudConfig.shouldRenderValheimFoodHud(HudConfig.getHotbarType());
    }
}
