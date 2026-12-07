package com.solvalheimdungeon.client;

import com.solvalheimdungeon.config.DungeonConfig;
import com.solvalheimdungeon.variety.VarietyRewards;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;

public final class VarietyText {
    private VarietyText() {}

    public static Component perTier() {
        List<Component> parts = new ArrayList<>();
        int health = DungeonConfig.VARIETY_HEALTH.getAsInt();
        if (health > 0) {
            parts.add(key("health", number(health / 2.0)));
        }
        int damage = DungeonConfig.VARIETY_DAMAGE.getAsInt();
        if (damage > 0) {
            parts.add(key("damage", damage));
        }
        if (VarietyRewards.ironsActive() && DungeonConfig.VARIETY_IRONS_POWER.getAsInt() > 0) {
            parts.add(key("irons", DungeonConfig.VARIETY_IRONS_POWER.getAsInt()));
        }
        if (VarietyRewards.spellEngineActive() && DungeonConfig.VARIETY_SPELL_ENGINE_POWER.getAsInt() > 0) {
            parts.add(key("spell_engine", DungeonConfig.VARIETY_SPELL_ENGINE_POWER.getAsInt()));
        }
        return join(parts);
    }

    private static Component key(String reward, Object amount) {
        return Component.translatable("message.sol_valheim_dungeon.variety.reward." + reward, amount);
    }

    private static Component join(List<Component> parts) {
        MutableComponent joined = Component.empty();
        for (int i = 0; i < parts.size(); i++) {
            if (i > 0) {
                joined.append(", ");
            }
            joined.append(parts.get(i));
        }
        return joined;
    }

    private static String number(double value) {
        return value == Math.rint(value)
                ? Long.toString((long) value)
                : String.format(Locale.ROOT, "%.2f", value)
                        .replaceAll("0+$", "")
                        .replaceAll("\\.$", "");
    }
}
