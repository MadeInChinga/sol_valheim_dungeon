package com.solvalheimdungeon.variety;

import com.solvalheimdungeon.SolValheimDungeon;
import com.solvalheimdungeon.config.DungeonConfig;
import com.solvalheimdungeon.food.FoodHolder;
import com.solvalheimdungeon.network.VarietyPayload;
import com.solvalheimdungeon.platform.Platform;
import java.util.List;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

public final class VarietyLogic {
    // The max health bonus Spice of Life: Carrot Edition saved on players, which would double the new tiers
    private static final ResourceLocation CARROT_HEALTH =
            ResourceLocation.fromNamespaceAndPath("solcarrot", "health_gained");
    private static final int EFFECT_INTERVAL = 20;

    private VarietyLogic() {}

    public static VarietyData data(Player player) {
        return ((FoodHolder) player).sol_valheim_dungeon$variety();
    }

    public static int tried(Player player) {
        return VarietyRules.countTried(data(player), player);
    }

    public static int tier(Player player) {
        return VarietyRules.enabled() ? VarietyRules.tier(tried(player)) : 0;
    }

    public static void onEaten(ServerPlayer player, ItemStack eaten) {
        if (!VarietyRules.enabled()
                || !VarietyRules.isFood(eaten, player)
                || DungeonConfig.VARIETY_SURVIVAL_ONLY.isEnabled() && !player.gameMode.isSurvival()) {
            return;
        }
        int before = tier(player);
        if (!data(player).add(BuiltInRegistries.ITEM.getKey(eaten.getItem()))) {
            return;
        }
        int after = tier(player);
        if (after != before) {
            VarietyRewards.applyAttributes(player, after, true);
            VarietyRewards.applyEffects(player, data(player), after);
        }
        VarietyPayload.Event event = !VarietyRules.counts(eaten, player)
                ? VarietyPayload.Event.SYNC
                : after > before ? VarietyPayload.Event.TIER : VarietyPayload.Event.NEW_FOOD;
        sync(player, event);
    }

    public static void login(ServerPlayer player) {
        VarietyRules.invalidate();
        removeCarrotHealth(player);
        int imported = data(player).takeImportedFromCarrot();
        if (imported > 0) {
            SolValheimDungeon.LOGGER.info(
                    "Imported {} tried foods from Spice of Life: Carrot Edition for {}",
                    imported,
                    player.getGameProfile().getName());
        }
        applyRewards(player);
    }

    public static void clone(Player original, Player player, boolean death) {
        boolean keepTried = !death || !DungeonConfig.VARIETY_RESET_ON_DEATH.isEnabled();
        // Respawning starts without effects, so the ones we gave are forgotten and applied again
        data(player).copyFrom(data(original), keepTried, !death);
        if (player instanceof ServerPlayer serverPlayer) {
            VarietyRewards.applyAttributes(serverPlayer, tier(player), false);
        }
    }

    public static void tick(ServerPlayer player) {
        if (player.tickCount % EFFECT_INTERVAL == 0 && player.isAlive()) {
            VarietyRewards.applyEffects(player, data(player), tier(player));
        }
    }

    public static void rulesChanged(MinecraftServer server) {
        VarietyRules.invalidate();
        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            applyRewards(player);
        }
    }

    public static void applyRewards(ServerPlayer player) {
        int tier = tier(player);
        VarietyRewards.applyAttributes(player, tier, false);
        VarietyRewards.applyEffects(player, data(player), tier);
    }

    public static void sync(ServerPlayer player, VarietyPayload.Event event) {
        Platform.send(player, new VarietyPayload(List.copyOf(data(player).tried()), event));
    }

    private static void removeCarrotHealth(ServerPlayer player) {
        AttributeInstance maxHealth = player.getAttribute(Attributes.MAX_HEALTH);
        if (maxHealth != null && maxHealth.removeModifier(CARROT_HEALTH)) {
            SolValheimDungeon.LOGGER.info(
                    "Removed the Spice of Life: Carrot Edition health bonus from {}",
                    player.getGameProfile().getName());
        }
    }
}
