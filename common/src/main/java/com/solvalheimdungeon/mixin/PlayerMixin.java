package com.solvalheimdungeon.mixin;

import com.solvalheimdungeon.SolValheimDungeon;
import com.solvalheimdungeon.food.FoodHolder;
import com.solvalheimdungeon.food.FoodSlots;
import com.solvalheimdungeon.variety.VarietyData;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Player.class)
public abstract class PlayerMixin implements FoodHolder {
    @Unique
    private FoodSlots sol_valheim_dungeon$slots;

    @Unique
    private VarietyData sol_valheim_dungeon$variety;

    @Override
    public FoodSlots sol_valheim_dungeon$slots() {
        if (sol_valheim_dungeon$slots == null) {
            sol_valheim_dungeon$slots = new FoodSlots();
        }
        return sol_valheim_dungeon$slots;
    }

    @Override
    public VarietyData sol_valheim_dungeon$variety() {
        if (sol_valheim_dungeon$variety == null) {
            sol_valheim_dungeon$variety = new VarietyData();
        }
        return sol_valheim_dungeon$variety;
    }

    @Inject(method = "addAdditionalSaveData", at = @At("TAIL"))
    private void sol_valheim_dungeon$save(CompoundTag tag, CallbackInfo ci) {
        Player player = (Player) (Object) this;
        CompoundTag data = sol_valheim_dungeon$slots().save(player.registryAccess());
        sol_valheim_dungeon$variety().save(data);
        tag.put(SolValheimDungeon.MOD_ID, data);
    }

    @Inject(method = "readAdditionalSaveData", at = @At("TAIL"))
    private void sol_valheim_dungeon$load(CompoundTag tag, CallbackInfo ci) {
        Player player = (Player) (Object) this;
        CompoundTag data = tag.getCompound(SolValheimDungeon.MOD_ID);
        sol_valheim_dungeon$slots().load(data, player.registryAccess());
        sol_valheim_dungeon$variety().load(data, tag);
    }
}
