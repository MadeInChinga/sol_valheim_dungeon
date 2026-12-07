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

        rules.comment("Base max health and the cap on how much extra health food can provide.")
                .push("health");
        BASE_HEALTH = rules.comment(
                        "Your max health when all food slots are empty, in health points (2 points = 1 heart).")
                .defineInRange("baseHealth", 10, 2, 20);
        TOTAL_HEALTH = rules.comment("Maximum total health you can reach from base health plus active food slots."
                        + " Extra health from gear and other mods still stacks on top.")
                .defineInRange("totalHealth", 100, 20, 800);
        rules.pop();

        rules.comment(
                        "Health regeneration granted by active food slots. Vanilla hunger regeneration is always disabled.")
                .push("regeneration");
        BASE_REGEN_RATE = rules.comment("Ticks needed to heal 1 health point when all food slots are empty."
                        + " Active foods lower this interval down to a minimum of 10 ticks.")
                .defineInRange("baseRegenRate", 110, 20, 200);
        REGEN_COOLDOWN = rules.comment("How many ticks regeneration pauses after taking damage."
                        + " Set to 0 to disable the pause (values from 1 to 19 are treated as 20).")
                .defineInRange("regenCooldown", 60, 0, 600);
        DISABLE_REGENERATION =
                rules.comment("Disable all health regeneration from food.").define("disableRegeneration", false);
        rules.pop();

        rules.comment("Food duration, slot refreshing, and eating behavior.").push("food");
        FOOD_DURATION = rules.comment("Multiplier for how long foods last (saturation * foodDuration * 10 ticks),"
                        + " clamped between 5 and 60 minutes.")
                .defineInRange("foodDuration", 180, 60, 600);
        BONUS_DURATION = rules.comment("Give foods with a max stack size of 16 or less a 20% duration bonus.")
                .define("bonusDuration", true);
        ALLOW_EARLY_REFRESH = rules.comment("Allow eating a food that is already active at any time to reset its timer."
                        + " When disabled, you can only refresh it during its last 30 seconds.")
                .define("allowEarlyRefresh", true);
        REFRESH_HEALS = rules.comment(
                        "Heal when refreshing a food that is already in one of your slots, just like eating a new food.")
                .define("refreshHeals", false);
        ALLOW_SATURATION = rules.comment("Keep the Saturation effect, plus Farmer's Delight Nourishment and Comfort,"
                        + " instead of clearing them after eating.")
                .define("allowSaturation", false);
        SLEEP_DEPLETION = rules.comment(
                        "Cut the remaining duration of all active food slots in half when sleeping through the night.")
                .define("sleepDepletion", false);
        rules.pop();

        rules.comment("Alerts and penalties triggered when a food slot expires.")
                .push("emptySlot");
        TIMEOUT_DAMAGE = rules.comment("Deal 1 starvation damage whenever a food slot expires.")
                .define("timeoutDamage", false);
        TIMEOUT_MESSAGE = rules.comment("Show a reminder message above the hotbar when a food slot expires.")
                .define("timeoutMessage", false);
        TIMEOUT_SOUND =
                rules.comment("Play a sound effect when a food slot expires.").define("timeoutSound", false);
        TIMEOUT_SOUND_ID = rules.comment("Sound event ID played when timeoutSound is enabled.")
                .define("timeoutSoundId", "minecraft:entity.player.burp", id -> ResourceLocation.tryParse(id) != null);
        rules.pop();

        rules.comment("Food variety tracking and tier progression.").push("variety");
        VARIETY = rules.comment("Track unique foods eaten by each player and unlock permanent tier bonuses.")
                .define("enabled", true);
        VARIETY_TIERS = rules.comment("Number of unique foods required to unlock each tier."
                        + " You can add as many thresholds as you want in any order.")
                .defineList(
                        "tiers",
                        List.of("5", "10", "15", "20", "25", "30", "35", "40", "45", "50", "55"),
                        VarietyEntries::isTier);
        VARIETY_MIN_FOOD_VALUE = rules.comment(
                        "Minimum nutrition value (in half drumsticks) a food must have to count toward variety.")
                .defineInRange("minimumFoodValue", 5, 0, 100);
        VARIETY_WHITELIST = rules.comment(
                        "If not empty, only matching foods count toward variety and the blacklist is ignored."
                                + " Accepts item IDs, * wildcards, or #tags.")
                .defineList("whitelist", List.of(), VarietyEntries::isFilter);
        VARIETY_BLACKLIST = rules.comment(
                        "Foods excluded from counting toward variety. Accepts item IDs, * wildcards, or #tags.")
                .defineList("blacklist", List.of(), VarietyEntries::isFilter);
        VARIETY_RESET_ON_DEATH = rules.comment("Reset a player's eaten food history and variety tiers on death.")
                .define("resetOnDeath", false);
        VARIETY_SURVIVAL_ONLY = rules.comment("Only count foods eaten while playing in Survival mode.")
                .define("survivalOnly", false);
        rules.pop();

        rules.comment("Permanent rewards unlocked as you climb variety tiers.").push("varietyRewards");
        VARIETY_HEALTH = rules.comment(
                        "Extra max health gained per tier, in health points (2 points = 1 heart). Set to 0 to disable.")
                .defineInRange("healthPerTier", 4, 0, 100);
        VARIETY_DAMAGE = rules.comment("Percentage bonus to total attack damage per tier. Set to 0 to disable.")
                .defineInRange("damagePercentPerTier", 1, 0, 100);
        VARIETY_IRONS = rules.comment(
                        "Grant Iron's Spells 'n Spellbooks spell power per tier when that mod is installed.")
                .define("ironsSpellPower", true);
        VARIETY_IRONS_POWER = rules.comment("Percentage of Iron's Spells 'n Spellbooks spell power gained per tier.")
                .defineInRange("ironsSpellPowerPercentPerTier", 2, 0, 100);
        VARIETY_SPELL_ENGINE = rules.comment(
                        "Grant Spell Engine generic spell power per tier when that mod is installed.")
                .define("spellEngineSpellPower", true);
        VARIETY_SPELL_ENGINE_POWER = rules.comment("Percentage of Spell Engine generic spell power gained per tier.")
                .defineInRange("spellEngineSpellPowerPercentPerTier", 2, 0, 100);
        VARIETY_ATTRIBUTES_PER_TIER = rules.comment(
                        "Custom attributes that scale with every tier, formatted as \"<attribute> <amount> [operation]\".",
                        "Supported operations are add_value (default), add_multiplied_base, and add_multiplied_total."
                                + " Amounts ending in % are divided by 100.",
                        "Example: \"minecraft:generic.armor 1\" adds 1 armor per tier.")
                .defineList("attributesPerTier", List.of(), VarietyEntries::isAttributePerTier);
        VARIETY_ATTRIBUTES_AT_TIER = rules.comment(
                        "Fixed attribute bonuses unlocked once you reach a specific tier,"
                                + " formatted as \"<tier> <attribute> <amount> [operation]\".",
                        "Example: \"5 minecraft:generic.movement_speed 5% add_multiplied_base\".")
                .defineList("attributesAtTier", List.of(), VarietyEntries::isAttributeAtTier);
        VARIETY_EFFECTS = rules.comment(
                        "Permanent status effects unlocked once you reach a specific tier,"
                                + " formatted as \"<tier> <effect> [level]\" (defaults to level 1).",
                        "Example: \"8 minecraft:regeneration 1\"."
                                + " Note that Absorption only grants its hearts once when applied.")
                .defineList("effectsAtTier", List.of(), VarietyEntries::isEffect);
        rules.pop();
        RULES = rules.build();

        ConfigBuilder client = ConfigBuilder.create(SolValheimDungeon.MOD_ID, ConfigType.CLIENT);
        client.comment(
                        "Food slot HUD placement and size. Automatically hidden when Ares HUD is handling the food display.")
                .push("hud");
        HUD_PRESET = client.comment("HUD placement preset. Choose default, bottom_left, or bottom_right,"
                        + " or select custom to use the X, Y, and scale settings below.")
                .defineEnum("preset", HudPreset.BOTTOM_RIGHT);
        HUD_X = client.comment("Horizontal offset in GUI pixels from the center of the screen for the first slot"
                        + " (only used with the custom preset).")
                .defineInRange("x", 47, -960, 960);
        HUD_Y = client.comment("Vertical offset in GUI pixels from the bottom of the screen"
                        + " (only used with the custom preset).")
                .defineInRange("y", -39, -540, 0);
        HUD_SCALE = client.comment("Scale multiplier for the food slots (only used with the custom preset).")
                .defineInRange("scale", 0.9, 0.25, 4.0);
        client.pop();
        client.comment("Visual and audio feedback for food variety progress.").push("variety");
        VARIETY_TOOLTIP = client.comment("Show in food tooltips whether you have already eaten an item.")
                .define("tooltip", true);
        VARIETY_HOTBAR_MESSAGES = client.comment(
                        "Display tier unlock messages above the hotbar instead of sending them to chat.")
                .define("messagesAboveHotbar", true);
        VARIETY_SOUNDS = client.comment("Play a sound effect when unlocking a new variety tier.")
                .define("sounds", true);
        VARIETY_PARTICLES = client.comment("Spawn particles when eating a new food or unlocking a variety tier.")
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
