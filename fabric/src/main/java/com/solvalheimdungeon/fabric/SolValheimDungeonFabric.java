package com.solvalheimdungeon.fabric;

import com.solvalheimdungeon.SolValheimDungeon;
import com.solvalheimdungeon.food.FoodBookItem;
import com.solvalheimdungeon.food.FoodLogic;
import com.solvalheimdungeon.network.FoodStatePayload;
import com.solvalheimdungeon.network.VarietyPayload;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.entity.event.v1.ServerEntityWorldChangeEvents;
import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerPlayer;

public final class SolValheimDungeonFabric implements ModInitializer {
    @Override
    public void onInitialize() {
        SolValheimDungeon.init();
        FoodBookItem foodBook =
                Registry.register(BuiltInRegistries.ITEM, SolValheimDungeon.id(FoodBookItem.ID), new FoodBookItem());
        ItemGroupEvents.modifyEntriesEvent(FoodBookItem.CREATIVE_TAB).register(entries -> entries.accept(foodBook));
        PayloadTypeRegistry.playS2C().register(FoodStatePayload.TYPE, FoodStatePayload.CODEC);
        PayloadTypeRegistry.playS2C().register(VarietyPayload.TYPE, VarietyPayload.CODEC);

        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> FoodLogic.login(handler.player));
        // alive is true when leaving the End and false on death
        ServerPlayerEvents.COPY_FROM.register(
                (oldPlayer, newPlayer, alive) -> FoodLogic.clone(oldPlayer, newPlayer, !alive));
        ServerPlayerEvents.AFTER_RESPAWN.register((oldPlayer, newPlayer, alive) -> FoodLogic.syncAll(newPlayer));
        ServerEntityWorldChangeEvents.AFTER_PLAYER_CHANGE_WORLD.register(
                (player, origin, destination) -> FoodLogic.syncAll(player));
        ServerTickEvents.END_SERVER_TICK.register(server -> {
            for (ServerPlayer player : server.getPlayerList().getPlayers()) {
                FoodLogic.serverTick(player);
            }
        });
    }
}
