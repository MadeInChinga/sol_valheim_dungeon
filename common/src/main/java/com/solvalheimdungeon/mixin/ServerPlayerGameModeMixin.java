package com.solvalheimdungeon.mixin;

import com.solvalheimdungeon.food.FoodLogic;
import com.solvalheimdungeon.food.FoodTags;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerPlayerGameMode;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.phys.BlockHitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ServerPlayerGameMode.class)
public abstract class ServerPlayerGameModeMixin {
    @Unique
    private BlockState sol_valheim_dungeon$clickedState;

    @Inject(method = "useItemOn", at = @At("HEAD"))
    private void sol_valheim_dungeon$rememberBlock(
            ServerPlayer player,
            Level level,
            ItemStack stack,
            InteractionHand hand,
            BlockHitResult hit,
            CallbackInfoReturnable<InteractionResult> cir) {
        BlockState state = level.getBlockState(hit.getBlockPos());
        sol_valheim_dungeon$clickedState = state.is(FoodTags.SLICEABLE_BLOCK) ? state : null;
    }

    @Inject(method = "useItemOn", at = @At("RETURN"))
    private void sol_valheim_dungeon$healForSlice(
            ServerPlayer player,
            Level level,
            ItemStack stack,
            InteractionHand hand,
            BlockHitResult hit,
            CallbackInfoReturnable<InteractionResult> cir) {
        BlockState before = sol_valheim_dungeon$clickedState;
        sol_valheim_dungeon$clickedState = null;
        if (before != null && sol_valheim_dungeon$sliceTaken(before, level.getBlockState(hit.getBlockPos()))) {
            FoodLogic.onSliceEaten(player);
        }
    }

    // Taking a slice either swaps the block or changes an int property like bites or servings, while lighting candles
    // does neither
    @Unique
    private static boolean sol_valheim_dungeon$sliceTaken(BlockState before, BlockState after) {
        if (!before.is(after.getBlock())) {
            return true;
        }
        for (Property<?> property : before.getProperties()) {
            if (property instanceof IntegerProperty
                    && !before.getValue(property).equals(after.getValue(property))) {
                return true;
            }
        }
        return false;
    }
}
