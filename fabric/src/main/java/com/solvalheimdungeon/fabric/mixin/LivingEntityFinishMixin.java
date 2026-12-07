package com.solvalheimdungeon.fabric.mixin;

import com.solvalheimdungeon.food.FoodLogic;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

// Fabric has no finish-eating event equivalent to NeoForge's LivingEntityUseItemEvent.Finish
@Mixin(LivingEntity.class)
public abstract class LivingEntityFinishMixin {
    @Redirect(
            method = "completeUsingItem",
            at =
                    @At(
                            value = "INVOKE",
                            target =
                                    "Lnet/minecraft/world/item/ItemStack;finishUsingItem(Lnet/minecraft/world/level/Level;"
                                            + "Lnet/minecraft/world/entity/LivingEntity;)Lnet/minecraft/world/item/ItemStack;"))
    private ItemStack sol_valheim_dungeon$finishEating(ItemStack stack, Level level, LivingEntity entity) {
        ItemStack eaten = stack.copy();
        ItemStack result = stack.finishUsingItem(level, entity);
        if (entity instanceof ServerPlayer player) {
            FoodLogic.onEaten(player, eaten);
        }
        return result;
    }
}
