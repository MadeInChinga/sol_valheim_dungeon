package com.solvalheimdungeon;

import com.mojang.logging.LogUtils;
import com.solvalheimdungeon.config.DungeonConfig;
import com.solvalheimdungeon.food.FoodLogic;
import com.solvalheimdungeon.variety.VarietyRules;
import net.minecraft.resources.ResourceLocation;
import org.slf4j.Logger;

public final class SolValheimDungeon {
    public static final String MOD_ID = "sol_valheim_dungeon";
    public static final Logger LOGGER = LogUtils.getLogger();

    private SolValheimDungeon() {}

    public static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(MOD_ID, path);
    }

    public static void init() {
        DungeonConfig.register();
        // Slate Config already syncs updated rules to clients, so we only need to reapply player bonuses here
        DungeonConfig.RULES.onServerChange(FoodLogic::rulesChanged);
        DungeonConfig.RULES.onChange(VarietyRules::invalidate);
    }
}
