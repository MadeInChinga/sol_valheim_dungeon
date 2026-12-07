package com.solvalheimdungeon.neoforge.compat.ares;

import com.super_awesome_baby.ares_hud.compat.AresHudCompatManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

// Trick Ares HUD into enabling its Valheim food display so we can feed it our slots
@Mixin(AresHudCompatManager.class)
public abstract class AresHudCompatManagerMixin {
    @Inject(method = "setup", at = @At("TAIL"))
    private static void sol_valheim_dungeon$enableFoodDisplay(CallbackInfo ci) {
        AresHudCompatManager.isSolValheimReforgedLoaded = true;
    }
}
