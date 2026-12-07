package com.solvalheimdungeon.mixin;

import com.solvalheimdungeon.food.FoodLogic;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Item.class)
public abstract class ItemMixin {
    // Returning fail lets the client fall back to the offhand item when slots are full
    @Inject(method = "use", at = @At("HEAD"), cancellable = true)
    private void sol_valheim_dungeon$checkSlots(
            Level level,
            Player player,
            InteractionHand hand,
            CallbackInfoReturnable<InteractionResultHolder<ItemStack>> cir) {
        ItemStack stack = player.getItemInHand(hand);
        if (!FoodLogic.canEat(player, stack)) {
            cir.setReturnValue(InteractionResultHolder.fail(stack));
        }
    }
}
