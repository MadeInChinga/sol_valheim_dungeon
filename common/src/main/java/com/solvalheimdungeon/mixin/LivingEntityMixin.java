package com.solvalheimdungeon.mixin;

import com.solvalheimdungeon.food.FoodLogic;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LivingEntity.class)
public abstract class LivingEntityMixin {
    // Catches modded foods that bypass Item.use
    @Inject(method = "startUsingItem", at = @At("HEAD"), cancellable = true)
    private void sol_valheim_dungeon$checkSlots(InteractionHand hand, CallbackInfo ci) {
        if ((Object) this instanceof Player player && !FoodLogic.canEat(player, player.getItemInHand(hand))) {
            ci.cancel();
        }
    }
}
