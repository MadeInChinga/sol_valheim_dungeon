package com.solvalheimdungeon.variety;

import com.solvalheimdungeon.config.DungeonConfig;
import com.solvalheimdungeon.food.FoodLogic;
import com.solvalheimdungeon.food.FoodTags;
import java.util.List;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

public final class VarietyRules {
    private static volatile int revision;

    private VarietyRules() {}

    public static boolean enabled() {
        return DungeonConfig.VARIETY.isEnabled();
    }

    public static void invalidate() {
        revision++;
    }

    public static boolean isFood(ItemStack stack, @Nullable LivingEntity entity) {
        return !stack.is(FoodTags.NOT_FOOD) && !stack.is(FoodTags.SPOILED) && FoodLogic.food(stack, entity) != null;
    }

    public static boolean counts(ItemStack stack, @Nullable LivingEntity entity) {
        if (stack.isEmpty() || stack.is(FoodTags.NOT_FOOD) || stack.is(FoodTags.SPOILED)) {
            return false;
        }
        FoodProperties food = FoodLogic.food(stack, entity);
        return food != null
                && food.nutrition() >= DungeonConfig.VARIETY_MIN_FOOD_VALUE.getAsInt()
                && VarietyEntries.allowed(stack);
    }

    public static int countTried(VarietyData data, @Nullable LivingEntity entity) {
        int current = revision;
        int cached = data.cachedCount(current);
        if (cached >= 0) {
            return cached;
        }
        int count = 0;
        for (ResourceLocation id : data.tried()) {
            Item item = BuiltInRegistries.ITEM.getOptional(id).orElse(null);
            if (item != null && counts(item.getDefaultInstance(), entity)) {
                count++;
            }
        }
        data.cacheCount(current, count);
        return count;
    }

    public static int tier(int count) {
        int tier = 0;
        for (int threshold : VarietyEntries.tiers()) {
            if (count >= threshold) {
                tier++;
            }
        }
        return tier;
    }

    public static int maxTier() {
        return VarietyEntries.tiers().size();
    }

    public static int nextThreshold(int count) {
        List<Integer> tiers = VarietyEntries.tiers();
        for (int threshold : tiers) {
            if (threshold > count) {
                return threshold;
            }
        }
        return -1;
    }
}
