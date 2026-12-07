package com.solvalheimdungeon.mixin;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodData;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(FoodData.class)
public abstract class FoodDataMixin {
    // Low enough to eat anything, high enough to sprint, and never low enough to starve
    @Unique
    private static final int sol_valheim_dungeon$PINNED_FOOD_LEVEL = 10;

    @Shadow
    private int foodLevel;

    @Inject(
            method = "tick",
            at = {@At("HEAD"), @At("TAIL")})
    private void sol_valheim_dungeon$pinFoodLevel(Player player, CallbackInfo ci) {
        foodLevel = sol_valheim_dungeon$PINNED_FOOD_LEVEL;
    }

    // Spoof naturalRegeneration as false here without touching the actual gamerule
    @ModifyVariable(method = "tick", at = @At("STORE"), ordinal = 0)
    private boolean sol_valheim_dungeon$noNaturalRegeneration(boolean naturalRegeneration) {
        return false;
    }
}
