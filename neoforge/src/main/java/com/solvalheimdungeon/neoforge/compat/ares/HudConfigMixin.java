package com.solvalheimdungeon.neoforge.compat.ares;

import com.super_awesome_baby.ares_hud.client.config.HotbarType;
import com.super_awesome_baby.ares_hud.client.config.HudConfig;
import com.super_awesome_baby.ares_hud.client.config.ValheimFoodHudMode;
import com.super_awesome_baby.ares_hud.compat.AresHudCompatManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

// Force Ares HUD mode on so Ares always owns the food display when installed
@Mixin(HudConfig.class)
public abstract class HudConfigMixin {
    @Inject(method = "getValheimFoodHudMode", at = @At("HEAD"), cancellable = true)
    private static void sol_valheim_dungeon$alwaysAres(CallbackInfoReturnable<ValheimFoodHudMode> cir) {
        cir.setReturnValue(ValheimFoodHudMode.ARES);
    }

    // Override directly since Ares HUD skips Finality here, and returning true also hides our own HUD
    @Inject(method = "shouldRenderValheimFoodHud", at = @At("HEAD"), cancellable = true)
    private static void sol_valheim_dungeon$renderInEveryLayout(HotbarType type, CallbackInfoReturnable<Boolean> cir) {
        cir.setReturnValue(AresHudCompatManager.isSolValheimReforgedLoaded && HudConfig.isCenterHudEnabled(type));
    }
}
