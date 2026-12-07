package com.solvalheimdungeon.neoforge.compat.ares;

import com.solvalheimdungeon.food.FoodLogic;
import com.solvalheimdungeon.food.FoodSlots;
import com.super_awesome_baby.ares_hud.compat.SolValheimCompat;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(SolValheimCompat.class)
public abstract class SolValheimCompatMixin {
    // Ares HUD expects all three slots in order, including empty ones
    @Inject(method = "getFoodSlots", at = @At("HEAD"), cancellable = true)
    private static void sol_valheim_dungeon$readSlots(
            Player player, CallbackInfoReturnable<List<SolValheimCompat.FoodSlotData>> cir) {
        List<SolValheimCompat.FoodSlotData> slots = new ArrayList<>(FoodSlots.COUNT);
        for (FoodSlots.Slot slot : FoodLogic.slots(player).all()) {
            slots.add(
                    slot.isEmpty()
                            ? new SolValheimCompat.FoodSlotData(ItemStack.EMPTY, 0, 0, 0)
                            : new SolValheimCompat.FoodSlotData(
                                    slot.stack(), slot.ticksLeft(), slot.healthBoost(), slot.regenTicks()));
        }
        cir.setReturnValue(List.copyOf(slots));
    }
}
