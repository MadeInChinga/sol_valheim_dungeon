package com.solvalheimdungeon.food;

import com.solvalheimdungeon.network.VarietyPayload;
import com.solvalheimdungeon.variety.VarietyLogic;
import java.util.function.Consumer;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public final class FoodBookItem extends Item {
    public static final String ID = "food_book";
    public static final ResourceKey<CreativeModeTab> CREATIVE_TAB =
            ResourceKey.create(Registries.CREATIVE_MODE_TAB, ResourceLocation.withDefaultNamespace("food_and_drinks"));
    private static Consumer<Player> opener = player -> {};

    public FoodBookItem() {
        super(new Properties().stacksTo(1));
    }

    // Keep the screen reference on the client so dedicated servers never load client classes
    public static void setOpener(Consumer<Player> handler) {
        opener = handler;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        if (level.isClientSide) {
            opener.accept(player);
        } else if (player instanceof ServerPlayer serverPlayer) {
            VarietyLogic.sync(serverPlayer, VarietyPayload.Event.SYNC);
        }
        return InteractionResultHolder.sidedSuccess(player.getItemInHand(hand), level.isClientSide);
    }
}
