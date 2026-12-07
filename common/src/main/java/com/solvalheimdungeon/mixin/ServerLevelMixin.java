package com.solvalheimdungeon.mixin;

import com.solvalheimdungeon.food.FoodLogic;
import java.util.function.BooleanSupplier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ServerLevel.class)
public abstract class ServerLevelMixin {
    @Unique
    private long sol_valheim_dungeon$dayTimeBefore;

    @Unique
    private long sol_valheim_dungeon$gameTimeBefore;

    @Unique
    private boolean sol_valheim_dungeon$anyoneSleeping;

    @Inject(method = "tick", at = @At("HEAD"))
    private void sol_valheim_dungeon$beforeTick(BooleanSupplier hasTimeLeft, CallbackInfo ci) {
        ServerLevel level = (ServerLevel) (Object) this;
        sol_valheim_dungeon$dayTimeBefore = level.getDayTime();
        sol_valheim_dungeon$gameTimeBefore = level.getGameTime();
        sol_valheim_dungeon$anyoneSleeping = level.players().stream().anyMatch(Player::isSleeping);
    }

    // Only count an actual night skip, not just getting out of bed
    @Inject(method = "tick", at = @At("TAIL"))
    private void sol_valheim_dungeon$afterTick(BooleanSupplier hasTimeLeft, CallbackInfo ci) {
        if (!sol_valheim_dungeon$anyoneSleeping) {
            return;
        }
        ServerLevel level = (ServerLevel) (Object) this;
        long skipped = level.getDayTime()
                - sol_valheim_dungeon$dayTimeBefore
                - (level.getGameTime() - sol_valheim_dungeon$gameTimeBefore);
        if (skipped > 0) {
            FoodLogic.nightSkipped(level);
        }
    }
}
