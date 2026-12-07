package com.solvalheimdungeon.mixin.client;

import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Gui.class)
public abstract class GuiMixin {
    // Hide the hunger icons while keeping the row height so air bubbles stay put
    @Inject(method = "renderFood", at = @At("HEAD"), cancellable = true)
    private void sol_valheim_dungeon$hideHunger(GuiGraphics graphics, Player player, int y, int x, CallbackInfo ci) {
        ci.cancel();
    }
}
