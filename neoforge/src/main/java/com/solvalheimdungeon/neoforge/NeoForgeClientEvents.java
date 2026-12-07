package com.solvalheimdungeon.neoforge;

import com.solvalheimdungeon.SolValheimDungeon;
import com.solvalheimdungeon.client.FoodBookScreen;
import com.solvalheimdungeon.client.FoodHud;
import com.solvalheimdungeon.client.FoodTooltips;
import com.solvalheimdungeon.food.FoodBookItem;
import com.solvalheimdungeon.neoforge.compat.AresBridge;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModList;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;

final class NeoForgeClientEvents {
    private NeoForgeClientEvents() {}

    static void register(IEventBus modBus) {
        FoodBookItem.setOpener(FoodBookScreen::open);
        modBus.addListener(NeoForgeClientEvents::registerLayers);
        modBus.addListener(NeoForgeClientEvents::setup);
        NeoForge.EVENT_BUS.addListener(NeoForgeClientEvents::tooltip);
    }

    private static void registerLayers(RegisterGuiLayersEvent event) {
        event.registerAbove(
                VanillaGuiLayers.FOOD_LEVEL,
                SolValheimDungeon.id("food_slots"),
                (graphics, deltaTracker) -> FoodHud.render(graphics));
    }

    private static void setup(FMLClientSetupEvent event) {
        if (ModList.get().isLoaded("ares_hud")) {
            FoodHud.setOtherHudDrawsFood(AresBridge::drawsFood);
        }
    }

    private static void tooltip(ItemTooltipEvent event) {
        FoodTooltips.append(event.getItemStack(), event.getToolTip(), event.getEntity());
    }
}
