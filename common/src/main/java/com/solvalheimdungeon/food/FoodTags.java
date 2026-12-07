package com.solvalheimdungeon.food;

import com.solvalheimdungeon.SolValheimDungeon;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;

public final class FoodTags {
    public static final TagKey<Item> SPOILED = item("spoiled_food");
    public static final TagKey<Item> NOT_FOOD = item("not_food");
    public static final TagKey<Item> ALWAYS_EDIBLE = item("always_edible");
    public static final TagKey<Item> LOW_NUTRIENTS = item("low_nutrients");
    public static final TagKey<Item> HIGH_NUTRIENTS = item("high_nutrients");
    public static final TagKey<Item> SLICEABLE_ITEM = item("sliceable_food");
    public static final TagKey<Block> SLICEABLE_BLOCK =
            TagKey.create(Registries.BLOCK, SolValheimDungeon.id("sliceable_food"));

    private FoodTags() {}

    private static TagKey<Item> item(String path) {
        return TagKey.create(Registries.ITEM, SolValheimDungeon.id(path));
    }
}
