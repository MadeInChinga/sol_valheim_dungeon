package com.solvalheimdungeon.neoforge;

import com.solvalheimdungeon.SolValheimDungeon;
import com.solvalheimdungeon.client.VarietyClient;
import com.solvalheimdungeon.food.FoodBookItem;
import com.solvalheimdungeon.food.FoodLogic;
import com.solvalheimdungeon.network.FoodStatePayload;
import com.solvalheimdungeon.network.VarietyPayload;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

@Mod(SolValheimDungeon.MOD_ID)
public final class SolValheimDungeonNeoForge {
    private static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(SolValheimDungeon.MOD_ID);
    public static final DeferredItem<FoodBookItem> FOOD_BOOK = ITEMS.register(FoodBookItem.ID, FoodBookItem::new);

    public SolValheimDungeonNeoForge(IEventBus modBus, Dist dist) {
        SolValheimDungeon.init();
        ITEMS.register(modBus);
        modBus.addListener(SolValheimDungeonNeoForge::registerPayloads);
        modBus.addListener(SolValheimDungeonNeoForge::addCreativeTabItems);
        NeoForge.EVENT_BUS.register(NeoForgeEvents.class);
        if (dist.isClient()) {
            NeoForgeClientEvents.register(modBus);
        }
    }

    private static void addCreativeTabItems(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey().equals(FoodBookItem.CREATIVE_TAB)) {
            event.accept(FOOD_BOOK);
        }
    }

    private static void registerPayloads(RegisterPayloadHandlersEvent event) {
        PayloadRegistrar registrar = event.registrar("1");
        registrar.playToClient(
                FoodStatePayload.TYPE,
                FoodStatePayload.CODEC,
                (payload, context) -> FoodLogic.slots(context.player())
                        .load(payload.data(), context.player().registryAccess()));
        registrar.playToClient(
                VarietyPayload.TYPE, VarietyPayload.CODEC, (payload, context) -> VarietyClient.receive(payload));
    }
}
