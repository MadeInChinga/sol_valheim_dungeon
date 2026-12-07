package com.solvalheimdungeon.client;

import com.solvalheimdungeon.config.DungeonConfig;
import com.solvalheimdungeon.food.FoodLogic;
import com.solvalheimdungeon.food.FoodTags;
import com.solvalheimdungeon.food.FoodValues;
import com.solvalheimdungeon.variety.VarietyLogic;
import com.solvalheimdungeon.variety.VarietyRules;
import java.util.List;
import java.util.Locale;
import net.minecraft.ChatFormatting;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

public final class FoodTooltips {
    private FoodTooltips() {}

    public static void append(ItemStack stack, List<Component> lines, @Nullable Player player) {
        FoodProperties food = FoodLogic.food(stack, player);
        if (food == null) {
            if (stack.is(FoodTags.SLICEABLE_ITEM)) {
                lines.add(line("slice", ChatFormatting.GRAY));
            }
            return;
        }
        if (stack.is(FoodTags.NOT_FOOD)) {
            return;
        }
        if (stack.is(FoodTags.SPOILED)) {
            lines.add(line("spoiled", ChatFormatting.GREEN));
            return;
        }

        FoodValues values = FoodValues.of(stack, food);
        lines.add(line("hearts", ChatFormatting.RED, hearts(values.healthBoost())));
        lines.add(line("regen", ChatFormatting.DARK_RED, values.regenTicks()));
        lines.add(line("minutes", ChatFormatting.GOLD, (int) Math.rint(values.durationTicks() / 1200.0)));
        if (stack.is(FoodTags.ALWAYS_EDIBLE)) {
            lines.add(line("always_edible", ChatFormatting.GRAY));
        }
        if (player != null && VarietyRules.enabled() && DungeonConfig.VARIETY_TOOLTIP.isEnabled()) {
            if (!VarietyRules.counts(stack, player)) {
                lines.add(line("variety.not_counted", ChatFormatting.DARK_GRAY));
            } else if (VarietyLogic.data(player).contains(BuiltInRegistries.ITEM.getKey(stack.getItem()))) {
                lines.add(line("variety.tried", ChatFormatting.DARK_GREEN));
            } else {
                lines.add(line("variety.not_tried", ChatFormatting.DARK_AQUA));
            }
        }
    }

    private static String hearts(float health) {
        float hearts = health / 2;
        return hearts == (int) hearts ? Integer.toString((int) hearts) : String.format(Locale.ROOT, "%.1f", hearts);
    }

    private static Component line(String key, ChatFormatting color, Object... args) {
        return Component.translatable("tooltip.sol_valheim_dungeon." + key, args)
                .withStyle(color);
    }
}
