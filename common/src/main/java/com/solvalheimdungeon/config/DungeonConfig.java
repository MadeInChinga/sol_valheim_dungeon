package com.solvalheimdungeon.config;

import com.slateconfig.api.BooleanValue;
import com.slateconfig.api.ConfigBuilder;
import com.slateconfig.api.ConfigSpec;
import com.slateconfig.api.ConfigType;
import com.slateconfig.api.DoubleValue;
import com.slateconfig.api.EnumValue;
import com.slateconfig.api.IntValue;
import com.slateconfig.api.SlateConfig;
import com.slateconfig.api.StringListValue;
import com.slateconfig.api.StringValue;
import com.solvalheimdungeon.SolValheimDungeon;
import com.solvalheimdungeon.variety.VarietyEntries;
import java.util.List;
import net.minecraft.resources.ResourceLocation;

public final class DungeonConfig {
    public enum HudPreset {
        DEFAULT,
        BOTTOM_LEFT,
        BOTTOM_RIGHT,
        CUSTOM
    }

    public static final ConfigSpec RULES;
    public static final IntValue BASE_HEALTH;
    public static final IntValue TOTAL_HEALTH;
    public static final IntValue BASE_REGEN_RATE;
    public static final IntValue REGEN_COOLDOWN;
    public static final BooleanValue DISABLE_REGENERATION;
    public static final IntValue FOOD_DURATION;
    public static final BooleanValue BONUS_DURATION;
    public static final BooleanValue ALLOW_EARLY_REFRESH;
    public static final BooleanValue REFRESH_HEALS;
    public static final BooleanValue ALLOW_SATURATION;
    public static final BooleanValue SLEEP_DEPLETION;
    public static final BooleanValue TIMEOUT_DAMAGE;
    public static final BooleanValue TIMEOUT_MESSAGE;
    public static final BooleanValue TIMEOUT_SOUND;
    public static final StringValue TIMEOUT_SOUND_ID;

    public static final BooleanValue VARIETY;
    public static final StringListValue VARIETY_TIERS;
    public static final IntValue VARIETY_MIN_FOOD_VALUE;
    public static final StringListValue VARIETY_WHITELIST;
    public static final StringListValue VARIETY_BLACKLIST;
    public static final BooleanValue VARIETY_RESET_ON_DEATH;
    public static final BooleanValue VARIETY_SURVIVAL_ONLY;
    public static final IntValue VARIETY_HEALTH;
    public static final IntValue VARIETY_DAMAGE;
    public static final BooleanValue VARIETY_IRONS;
    public static final IntValue VARIETY_IRONS_POWER;
    public static final BooleanValue VARIETY_SPELL_ENGINE;
    public static final IntValue VARIETY_SPELL_ENGINE_POWER;
    public static final StringListValue VARIETY_ATTRIBUTES_PER_TIER;
    public static final StringListValue VARIETY_ATTRIBUTES_AT_TIER;
    public static final StringListValue VARIETY_EFFECTS;

    public static final ConfigSpec CLIENT;
    public static final EnumValue<HudPreset> HUD_PRESET;
    public static final IntValue HUD_X;
    public static final IntValue HUD_Y;
    public static final DoubleValue HUD_SCALE;
    public static final BooleanValue VARIETY_TOOLTIP;
    public static final BooleanValue VARIETY_HOTBAR_MESSAGES;
    public static final BooleanValue VARIETY_SOUNDS;
    public static final BooleanValue VARIETY_PARTICLES;

    static {
        ConfigBuilder rules = ConfigBuilder.create(SolValheimDungeon.MOD_ID, ConfigType.SERVER);

        rules.comment("Base max health and how much extra health food can add").push("health");
        BASE_HEALTH = rules.comment("Max health when all food slots are empty, in health points (2 per heart)")
                .defineInRange("baseHealth", 10, 2, 20);
        TOTAL_HEALTH = rules.comment(
                        "Max total health from base health and food slots, while gear and other mods still stack on top")
                .defineInRange("totalHealth", 100, 20, 800);
        rules.pop();

        rules.comment("Health regeneration from active foods, since vanilla hunger regen stays off")
                .push("regeneration");
        BASE_REGEN_RATE = rules.comment(
                        "Ticks to heal 1 health point with empty slots, sped up by active foods down to 10 ticks")
                .defineInRange("baseRegenRate", 110, 20, 200);
        REGEN_COOLDOWN = rules.comment(
                        "Ticks regeneration pauses after taking damage, or 0 for no pause (1 to 19 count as 20)")
                .defineInRange("regenCooldown", 60, 0, 600);
        DISABLE_REGENERATION =
                rules.comment("Turn off all health regeneration from food").define("disableRegeneration", false);
        rules.pop();

        rules.comment("Food duration, slot refreshing, and eating behavior").push("food");
        FOOD_DURATION = rules.comment(
                        "Multiplier for how long foods last (saturation * foodDuration * 10 ticks, clamped to 5 to 60 minutes)")
                .defineInRange("foodDuration", 180, 60, 600);
        BONUS_DURATION = rules.comment("Give foods that stack to 16 or less a 20% duration bonus")
                .define("bonusDuration", true);
        ALLOW_EARLY_REFRESH = rules.comment(
                        "Let you refresh an active food at any time instead of waiting for its last 30 seconds")
                .define("allowEarlyRefresh", true);
        REFRESH_HEALS = rules.comment("Heal when refreshing a food already in a slot, just like eating a new one")
                .define("refreshHeals", false);
        ALLOW_SATURATION = rules.comment(
                        "Keep Saturation and Farmer's Delight Nourishment and Comfort instead of clearing them after eating")
                .define("allowSaturation", false);
        SLEEP_DEPLETION = rules.comment("Halve the remaining time on active food slots when sleeping through the night")
                .define("sleepDepletion", false);
        rules.pop();

        rules.comment("What happens when a food slot runs out").push("emptySlot");
        TIMEOUT_DAMAGE = rules.comment("Deal 1 starvation damage whenever a food slot expires")
                .define("timeoutDamage", false);
        TIMEOUT_MESSAGE = rules.comment("Show a reminder above the hotbar when a food slot expires")
                .define("timeoutMessage", false);
        TIMEOUT_SOUND = rules.comment("Play a sound when a food slot expires").define("timeoutSound", false);
        TIMEOUT_SOUND_ID = rules.comment("Sound event played when timeoutSound is on")
                .define("timeoutSoundId", "minecraft:entity.player.burp", id -> ResourceLocation.tryParse(id) != null);
        rules.pop();

        rules.comment("Food variety tracking and tier progression").push("variety");
        VARIETY = rules.comment("Track unique foods eaten and unlock permanent tier bonuses")
                .define("enabled", true);
        VARIETY_TIERS = rules.comment("How many unique foods unlock each tier, in any order and as many as you want")
                .defineList(
                        "tiers",
                        List.of("5", "10", "15", "20", "25", "30", "35", "40", "45", "50", "55"),
                        VarietyEntries::isTier);
        VARIETY_MIN_FOOD_VALUE = rules.comment(
                        "Minimum nutrition in half drumsticks for a food to count toward variety")
                .defineInRange("minimumFoodValue", 5, 0, 100);
        VARIETY_WHITELIST = rules.comment(
                        "Only these foods count toward variety when the list has entries (ignores blacklist, accepts item IDs, * wildcards, or #tags)")
                .defineList("whitelist", List.of(), VarietyEntries::isFilter);
        VARIETY_BLACKLIST = rules.comment(
                        "Foods that never count toward variety (accepts item IDs, * wildcards, or #tags)")
                .defineList("blacklist", List.of(), VarietyEntries::isFilter);
        VARIETY_RESET_ON_DEATH = rules.comment("Reset eaten food history and variety tiers on death")
                .define("resetOnDeath", false);
        VARIETY_SURVIVAL_ONLY =
                rules.comment("Only count foods eaten in Survival mode").define("survivalOnly", false);
        rules.pop();

        rules.comment("Permanent rewards unlocked as you reach variety tiers").push("varietyRewards");
        VARIETY_HEALTH = rules.comment("Extra max health per tier in health points (2 per heart, 0 to disable)")
                .defineInRange("healthPerTier", 4, 0, 100);
        VARIETY_DAMAGE = rules.comment("Extra attack damage percentage per tier (0 to disable)")
                .defineInRange("damagePercentPerTier", 1, 0, 100);
        VARIETY_IRONS = rules.comment("Add Iron's Spells 'n Spellbooks spell power per tier when that mod is installed")
                .define("ironsSpellPower", true);
        VARIETY_IRONS_POWER = rules.comment("Iron's Spells 'n Spellbooks spell power percentage per tier")
                .defineInRange("ironsSpellPowerPercentPerTier", 2, 0, 100);
        VARIETY_SPELL_ENGINE = rules.comment("Add Spell Engine generic spell power per tier when that mod is installed")
                .define("spellEngineSpellPower", true);
        VARIETY_SPELL_ENGINE_POWER = rules.comment("Spell Engine generic spell power percentage per tier")
                .defineInRange("spellEngineSpellPowerPercentPerTier", 2, 0, 100);
        VARIETY_ATTRIBUTES_PER_TIER = rules.comment(
                        "Extra attributes that scale with every tier: \"<attribute> <amount> [operation]\"",
                        "Operations: add_value (default), add_multiplied_base, add_multiplied_total (% values divide by 100)",
                        "Example: \"minecraft:generic.armor 1\"")
                .defineList("attributesPerTier", List.of(), VarietyEntries::isAttributePerTier);
        VARIETY_ATTRIBUTES_AT_TIER = rules.comment(
                        "One time attribute bonuses unlocked at a tier: \"<tier> <attribute> <amount> [operation]\"",
                        "Example: \"5 minecraft:generic.movement_speed 5% add_multiplied_base\"")
                .defineList("attributesAtTier", List.of(), VarietyEntries::isAttributeAtTier);
        VARIETY_EFFECTS = rules.comment(
                        "Permanent effects unlocked at a tier: \"<tier> <effect> [level]\" (level 1 by default)",
                        "Example: \"8 minecraft:regeneration 1\" (Absorption only gives its hearts once when applied)")
                .defineList("effectsAtTier", List.of(), VarietyEntries::isEffect);
        rules.pop();
        RULES = rules.build();

        ConfigBuilder client = ConfigBuilder.create(SolValheimDungeon.MOD_ID, ConfigType.CLIENT);
        client.comment("Food slot HUD placement and size (auto hidden while Ares HUD draws the slots)")
                .push("hud");
        HUD_PRESET = client.comment(
                        "Where to place the food slots (default, bottom_left, bottom_right, or custom to use X, Y, and scale below)")
                .defineEnum("preset", HudPreset.BOTTOM_RIGHT);
        HUD_X = client.comment("Horizontal offset in GUI pixels from the screen center for the custom preset")
                .defineInRange("x", 47, -960, 960);
        HUD_Y = client.comment("Vertical offset in GUI pixels from the bottom of the screen for the custom preset")
                .defineInRange("y", -39, -540, 0);
        HUD_SCALE = client.comment("Scale multiplier for the food slots when using the custom preset")
                .defineInRange("scale", 0.9, 0.25, 4.0);
        client.pop();
        client.comment("Visual and audio feedback for food variety").push("variety");
        VARIETY_TOOLTIP = client.comment("Show in food tooltips whether you have already eaten an item")
                .define("tooltip", true);
        VARIETY_HOTBAR_MESSAGES = client.comment("Show tier unlock messages above the hotbar instead of in chat")
                .define("messagesAboveHotbar", true);
        VARIETY_SOUNDS =
                client.comment("Play a sound when unlocking a new variety tier").define("sounds", true);
        VARIETY_PARTICLES = client.comment("Spawn particles when eating a new food or unlocking a variety tier")
                .define("particles", true);
        client.pop();
        CLIENT = client.build();
    }

    private DungeonConfig() {}

    public static void register() {
        SlateConfig.register(RULES);
        SlateConfig.register(CLIENT);
    }

    // 0 disables the cooldown, while any non-zero value is clamped to at least 20 ticks
    public static int regenCooldown() {
        int ticks = REGEN_COOLDOWN.getAsInt();
        return ticks == 0 ? 0 : Math.max(ticks, 20);
    }
}
