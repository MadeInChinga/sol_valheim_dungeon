package com.solvalheimdungeon.fabric;

import com.solvalheimdungeon.client.FoodBookScreen;
import com.solvalheimdungeon.client.FoodHud;
import com.solvalheimdungeon.client.FoodTooltips;
import com.solvalheimdungeon.client.VarietyClient;
import com.solvalheimdungeon.food.FoodBookItem;
import com.solvalheimdungeon.food.FoodLogic;
import com.solvalheimdungeon.network.FoodStatePayload;
import com.solvalheimdungeon.network.VarietyPayload;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.item.v1.ItemTooltipCallback;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.Minecraft;

public final class SolValheimDungeonFabricClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        FoodBookItem.setOpener(FoodBookScreen::open);
        ClientPlayNetworking.registerGlobalReceiver(
                FoodStatePayload.TYPE,
                (payload, context) -> FoodLogic.slots(context.player())
                        .load(payload.data(), context.player().registryAccess()));
        ClientPlayNetworking.registerGlobalReceiver(
                VarietyPayload.TYPE, (payload, context) -> VarietyClient.receive(payload));

        HudRenderCallback.EVENT.register((graphics, deltaTracker) -> FoodHud.render(graphics));
        ItemTooltipCallback.EVENT.register(
                (stack, context, flag, lines) -> FoodTooltips.append(stack, lines, Minecraft.getInstance().player));
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.player != null && !client.isPaused()) {
                FoodLogic.clientTick(client.player);
            }
        });
    }
}
