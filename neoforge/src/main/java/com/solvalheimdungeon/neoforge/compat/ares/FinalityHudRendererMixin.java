package com.solvalheimdungeon.neoforge.compat.ares;

import com.llamalad7.mixinextras.sugar.Local;
import com.super_awesome_baby.ares_hud.client.config.AuxiliaryHudGroup;
import com.super_awesome_baby.ares_hud.client.config.HotbarType;
import com.super_awesome_baby.ares_hud.client.config.HudConfig;
import com.super_awesome_baby.ares_hud.client.config.HudProperties;
import com.super_awesome_baby.ares_hud.client.gui.BuffRenderer;
import com.super_awesome_baby.ares_hud.client.gui.DynamicHudElement;
import com.super_awesome_baby.ares_hud.client.gui.DynamicHudRenderContext;
import com.super_awesome_baby.ares_hud.client.gui.FinalityHudRenderer;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(FinalityHudRenderer.class)
public abstract class FinalityHudRendererMixin {
    @Unique
    private static final int GROUP_WIDTH = 100;

    @Unique
    private static final int EFFECT_SIZE = 10;

    @Inject(method = "render", at = @At("TAIL"))
    private static void sol_valheim_dungeon$renderFood(
            GuiGraphics graphics,
            int screenWidth,
            int screenHeight,
            LocalPlayer player,
            HotbarType type,
            CallbackInfo ci) {
        if (!HudConfig.shouldRenderValheimFoodHud(type)) {
            return;
        }

        HudProperties properties =
                HudConfig.getAuxiliaryGroupProperties(screenWidth, screenHeight, type, AuxiliaryHudGroup.VALHEIM_FOOD);
        graphics.pose().pushPose();
        graphics.pose().translate((float) properties.x, (float) properties.y, 0.0F);
        graphics.pose().scale(properties.scale, properties.scale, 1.0F);
        DynamicHudRenderContext.render(
                graphics,
                DynamicHudElement.VALHEIM_FOOD,
                () -> BuffRenderer.renderSeparateValheimFoodSlots(graphics, GROUP_WIDTH, player));
        graphics.pose().popPose();
    }

    // Flip status effects upward when the HUD sits in the lower half so they don't clip off screen
    @ModifyVariable(method = "renderEffects", at = @At("STORE"), name = "drawY")
    private static int sol_valheim_dungeon$growEffectsUpward(
            int y, @Local(argsOnly = true) GuiGraphics graphics, @Local(argsOnly = true) HotbarType type) {
        if (!sol_valheim_dungeon$inLowerHalf(graphics, type)) {
            return y;
        }

        return FinalityHudRenderer.getUnscaledHeight(type) - EFFECT_SIZE - y;
    }

    @Unique
    private static boolean sol_valheim_dungeon$inLowerHalf(GuiGraphics graphics, HotbarType type) {
        HudProperties properties = HudConfig.getCenterHudProperties(graphics.guiWidth(), graphics.guiHeight(), type);
        float middle = properties.y + FinalityHudRenderer.getUnscaledHeight(type) * properties.scale / 2.0F;
        return middle > graphics.guiHeight() / 2.0F;
    }
}
