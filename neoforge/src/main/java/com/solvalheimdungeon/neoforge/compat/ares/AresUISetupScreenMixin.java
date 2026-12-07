package com.solvalheimdungeon.neoforge.compat.ares;

import com.super_awesome_baby.ares_hud.client.config.AuxiliaryHudGroup;
import com.super_awesome_baby.ares_hud.client.config.HotbarType;
import com.super_awesome_baby.ares_hud.client.config.HudConfig;
import com.super_awesome_baby.ares_hud.client.config.HudProperties;
import com.super_awesome_baby.ares_hud.client.gui.screen.config.AresUIComponent;
import com.super_awesome_baby.ares_hud.client.gui.screen.config.AresUISetupScreen;
import com.super_awesome_baby.ares_hud.client.gui.screen.config.components.AuxiliaryHudGroupUIComponent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AresUISetupScreen.class)
public abstract class AresUISetupScreenMixin {
    @Shadow
    private <T extends AresUIComponent> T registerComponent(T component, boolean isActive) {
        throw new AssertionError();
    }

    // Ares HUD skips the food group on Finality layouts since they lack a separate center HUD, though the editor saves
    // it fine once registered
    @Inject(method = "initComponents", at = @At("TAIL"))
    private void sol_valheim_dungeon$addFinalityFood(
            int screenWidth, int screenHeight, HotbarType type, CallbackInfo ci) {
        if (!type.isFinality()) {
            return;
        }

        HudProperties properties =
                HudConfig.getAuxiliaryGroupProperties(screenWidth, screenHeight, type, AuxiliaryHudGroup.VALHEIM_FOOD);
        this.registerComponent(
                new AuxiliaryHudGroupUIComponent(
                        properties.x,
                        properties.y,
                        properties.scale,
                        AuxiliaryHudGroup.VALHEIM_FOOD,
                        (AresUISetupScreen) (Object) this,
                        (x, y, scale) -> HudConfig.setAuxiliaryGroupProperties(
                                x, y, scale, screenWidth, screenHeight, type, AuxiliaryHudGroup.VALHEIM_FOOD)),
                HudConfig.isCenterHudEnabled(type));
    }
}
