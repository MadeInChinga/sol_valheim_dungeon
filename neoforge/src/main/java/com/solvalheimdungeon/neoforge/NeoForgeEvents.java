package com.solvalheimdungeon.neoforge;

import com.solvalheimdungeon.food.FoodLogic;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.entity.living.LivingEntityUseItemEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

public final class NeoForgeEvents {
    private NeoForgeEvents() {}

    // NeoForge's getItem() is already a copy taken before consumption
    @SubscribeEvent
    public static void finishEating(LivingEntityUseItemEvent.Finish event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            FoodLogic.onEaten(player, event.getItem());
        }
    }

    @SubscribeEvent
    public static void clone(PlayerEvent.Clone event) {
        FoodLogic.clone(event.getOriginal(), event.getEntity(), event.isWasDeath());
    }

    @SubscribeEvent
    public static void login(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            FoodLogic.login(player);
        }
    }

    @SubscribeEvent
    public static void respawn(PlayerEvent.PlayerRespawnEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            FoodLogic.syncAll(player);
        }
    }

    @SubscribeEvent
    public static void changeDimension(PlayerEvent.PlayerChangedDimensionEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            FoodLogic.syncAll(player);
        }
    }

    @SubscribeEvent
    public static void tick(PlayerTickEvent.Post event) {
        Player player = event.getEntity();
        if (player instanceof ServerPlayer serverPlayer) {
            FoodLogic.serverTick(serverPlayer);
        } else if (player.level().isClientSide) {
            FoodLogic.clientTick(player);
        }
    }
}
