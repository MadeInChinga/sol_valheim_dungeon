package com.solvalheimdungeon.food;

import com.solvalheimdungeon.config.DungeonConfig;
import net.minecraft.util.Mth;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.ItemStack;

public record FoodValues(float healthBoost, int regenTicks, int durationTicks, int nutrition) {
    public static final int MIN_DURATION = 5 * 60 * 20;
    public static final int MAX_DURATION = 60 * 60 * 20;
    private static final int SMALL_STACK = 16;

    public static FoodValues of(ItemStack stack, FoodProperties food) {
        int nutrition = food.nutrition();
        if (stack.is(FoodTags.LOW_NUTRIENTS)) {
            return new FoodValues(1, 5, MIN_DURATION, nutrition);
        }
        if (stack.is(FoodTags.HIGH_NUTRIENTS)) {
            return new FoodValues(14, 70, MAX_DURATION, nutrition);
        }

        // FoodProperties.saturation() is already the full saturation value in 1.21
        double ticksPerSaturation = DungeonConfig.FOOD_DURATION.getAsInt() * 10;
        if (DungeonConfig.BONUS_DURATION.isEnabled() && stack.getMaxStackSize() <= SMALL_STACK) {
            ticksPerSaturation *= 1.2;
        }
        int duration = (int) Mth.clamp(food.saturation() * ticksPerSaturation, MIN_DURATION, MAX_DURATION);
        return new FoodValues(nutrition, nutrition * 5, duration, nutrition);
    }
}
