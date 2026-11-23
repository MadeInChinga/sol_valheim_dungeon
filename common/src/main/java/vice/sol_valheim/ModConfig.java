package vice.sol_valheim;

import me.shedaniel.autoconfig.ConfigData;
import me.shedaniel.autoconfig.annotation.Config;
import me.shedaniel.autoconfig.annotation.ConfigEntry;
import me.shedaniel.autoconfig.serializer.PartitioningSerializer;
import me.shedaniel.cloth.clothconfig.shadowed.blue.endless.jankson.Comment;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.entity.player.Player;
import vice.sol_valheim.accessors.LunchContainerAccessor;

import java.util.ArrayList;
import java.util.Map;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import java.util.LinkedHashMap;
import java.util.List;

@Config(name = SOLValheim.MOD_ID)
@Config.Gui.Background("minecraft:textures/block/stone.png")
public class ModConfig extends PartitioningSerializer.GlobalData {

    public static Common.FoodConfig getFoodConfig(Item item) {
        if (FoodExclusions.isExcluded(item) || SupplementariesCompat.isLunchBasket(item)) return null;
        var isDrink = item.getDefaultInstance().getUseAnimation() == UseAnim.DRINK;
        var properties = vice.sol_valheim.platform.Platform.foodProperties(item.getDefaultInstance(), null);
        if(item != Items.CAKE && properties == null && !isDrink)
            return null;

        var existing = SOLValheim.Config.common.foodConfigs.get(BuiltInRegistries.ITEM.getKey(item).toString());
        if (existing == null)
        {
            var registry = BuiltInRegistries.ITEM.getKey(item).toString();

            var food = item == Items.CAKE
                    ? GameVersion.makeFood(10, 0.7f)
                    : properties;

            if (isDrink) {
                if (registry.contains("potion")) {
                    food = GameVersion.makeFood(4, 0.75f);
                }
                else if (registry.contains("milk")) {
                    food = GameVersion.makeFood(6, 1f);
                }
                else {
                    food = GameVersion.makeFood(2, 0.5f);
                }
            }

            existing = new Common.FoodConfig();
            existing.nutrition = GameVersion.nutrition(food);
            existing.healthRegenModifier = 1f;
            existing.saturationModifier = (GameVersion.nutrition(food) == 0 ? 0f : GameVersion.saturation(food) / (GameVersion.nutrition(food) * 2f));

            if (registry.startsWith("farmers"))
            {
                existing.nutrition = (int) ((existing.nutrition * 1.25));
                existing.saturationModifier = existing.saturationModifier * 1.10f;
                existing.healthRegenModifier = 1.25f;
            }

            if (registry.equals("minecraft:golden_apple") || registry.equals("minecraft:enchanted_golden_apple")) {
                existing.nutrition = 10;
                existing.healthRegenModifier = 1.5f;
            }

            SOLValheim.Config.common.foodConfigs.put(BuiltInRegistries.ITEM.getKey(item).toString(), existing);
        }

        return existing;
    }

    public static Common.FoodConfig getFoodConfig(ItemStack stack, LivingEntity entity) {
        if (stack.isEmpty() || FoodExclusions.isExcluded(stack) || SupplementariesCompat.isLunchBasket(stack.getItem())) return null;
        if (stack.getItem() instanceof LunchContainerAccessor container && entity instanceof Player player)
            return getContainerFoodConfig(stack, container.sol_valheim$getActualFood(player, stack), entity);
        var actual = vice.sol_valheim.platform.Platform.foodProperties(stack, entity);
        boolean drink = stack.getUseAnimation() == UseAnim.DRINK;
        if (actual == null && !drink && !stack.is(Items.CAKE)) return null;
        var base = getFoodConfig(stack.getItem());
        // Some items become edible only after receiving data components.
        if (base == null) base = new Common.FoodConfig();
        if (actual == null || !base.useStackFoodValues) return base;
        var defaults = vice.sol_valheim.platform.Platform.foodProperties(stack.getItem().getDefaultInstance(), entity);
        if (defaults != null && GameVersion.nutrition(actual) == GameVersion.nutrition(defaults)
                && Float.compare(GameVersion.saturation(actual), GameVersion.saturation(defaults)) == 0) return base;

        var evaluated = base.copy();
        float actualModifier = GameVersion.nutrition(actual) == 0 ? 0f : GameVersion.saturation(actual) / (GameVersion.nutrition(actual) * 2f);
        float defaultModifier = defaults == null || GameVersion.nutrition(defaults) == 0
                ? 0f : GameVersion.saturation(defaults) / (GameVersion.nutrition(defaults) * 2f);
        // Preserve configured scaling while applying the actual stack's food values.
        evaluated.nutrition = Mth.clamp(defaults != null && GameVersion.nutrition(defaults) > 0
                ? Math.round(GameVersion.nutrition(actual) * ((float) base.nutrition / GameVersion.nutrition(defaults)))
                : GameVersion.nutrition(actual), 0, 1000);
        evaluated.saturationModifier = finite(defaultModifier > 0
                ? actualModifier * base.saturationModifier / defaultModifier : actualModifier, 1f, 0f, 100f);
        return evaluated;
    }

    public static Common.FoodConfig getContainerFoodConfig(ItemStack container, ItemStack consumed, LivingEntity entity) {
        if (container.isEmpty() || consumed.isEmpty() || FoodExclusions.isExcluded(container)) return null;
        var selected = getFoodConfig(consumed, entity);
        if (selected == null) return null;
        var base = getFoodConfig(container.getItem());
        if (base == null) return null;
        if (!base.useStackFoodValues) {
            var evaluated = base.copy();
            evaluated.consumedItem = consumed.getItem();
            return evaluated;
        }
        // Store a snapshot of the eaten food's values, with the container as slot identity.
        var evaluated = selected.copy();
        evaluated.consumedItem = consumed.getItem();
        evaluated.healthRegenModifier = finite(selected.healthRegenModifier * base.healthRegenModifier, 1f, 0f, 100f);
        evaluated.extraEffects.addAll(base.extraEffects);
        return evaluated;
    }

    public void validate() {
        if (common == null) common = new Common();
        if (client == null) client = new Client();
        client.hudPositionX = finite(client.hudPositionX, 0.5f, 0f, 1f);
        client.hudPositionY = finite(client.hudPositionY, 1f, 0f, 1f);
        common.maxSlots = Mth.clamp(common.maxSlots, 2, 5);
        common.maxHealth = Mth.clamp(common.maxHealth, 1, 1000);
        common.startingHealth = Mth.clamp(common.startingHealth, 1, Math.min(20, common.maxHealth));
        common.defaultTimer = Mth.clamp(common.defaultTimer, 1, 86400);
        common.regenDelay = Math.max(0, common.regenDelay);
        common.respawnGracePeriod = Math.max(0, common.respawnGracePeriod);
        common.regenSpeedModifier = finite(common.regenSpeedModifier, 1f, 0.01f, 100f);
        common.speedBoost = finite(common.speedBoost, 0.2f, 0f, 10f);
        common.eatAgainPercentage = finite(common.eatAgainPercentage, 0.2f, 0f, 1f);
        common.drinkSlotFoodEffectivenessBonus = finite(common.drinkSlotFoodEffectivenessBonus, 0.1f, 0f, 10f);
        common.hungerSecondsPerPoint = finite(common.hungerSecondsPerPoint, 60f, 0f, 86400f);
        common.exhaustionSecondsPerPoint = finite(common.exhaustionSecondsPerPoint, 10f, 0f, 86400f);
        common.hungerConsumptionExponent = finite(common.hungerConsumptionExponent, 0.5f, 0f, 2f);
        if (common.foodBlacklist == null) common.foodBlacklist = new ArrayList<>();
        FoodExclusions.validate(common);
        if (common.foodConfigs == null) common.foodConfigs = new LinkedHashMap<>();
        common.foodConfigs.values().removeIf(java.util.Objects::isNull);
        for (var food : common.foodConfigs.values()) {
            food.nutrition = Mth.clamp(food.nutrition, 0, 1000);
            food.saturationModifier = finite(food.saturationModifier, 1f, 0f, 100f);
            food.healthRegenModifier = finite(food.healthRegenModifier, 1f, 0f, 100f);
            if (food.extraEffects == null) food.extraEffects = new ArrayList<>();
            food.extraEffects.removeIf(java.util.Objects::isNull);
        }
    }

    private static float finite(float value, float fallback, float min, float max) {
        return Float.isFinite(value) ? Mth.clamp(value, min, max) : fallback;
    }

    @ConfigEntry.Category("common")
    @ConfigEntry.Gui.TransitiveObject()
    public Common common = new Common();

    @ConfigEntry.Category("client")
    @ConfigEntry.Gui.TransitiveObject()
    public Client client = new Client();

    @Config(name = "common")
    public static final class Common implements ConfigData {

        @Comment("Base food duration in seconds. At 180, bread lasts 9 minutes. See foodConfigs for the formula.")
        @ConfigEntry.Gui.Tooltip()
        public int defaultTimer = 180;

        @Comment("Ticks between heals = round(5 × regenSpeedModifier), minimum 1. Set to 2 to heal half as often as at 1.")
        @ConfigEntry.Gui.Tooltip()
        public float regenSpeedModifier = 1f;

        @Comment("Wait this many ticks after taking damage before healing. 200 ticks = 10 seconds.")
        @ConfigEntry.Gui.Tooltip()
        public int regenDelay = 20 * 10;

        @Comment("Seconds you can sprint with an empty stomach after spawning.")
        @ConfigEntry.Gui.Tooltip()
        public int respawnGracePeriod = 60 * 5;

        @Comment("Keep food and drinks on death. When off, anything below 20% expires. The rest keep one fifth of their remaining time.")
        @ConfigEntry.Gui.Tooltip()
        public boolean keepFoodOnDeath = false;

        @Comment("Speed bonus at 10 hearts from starting health and food combined. 0.2 adds 20%. Set to 0 to turn it off.")
        @ConfigEntry.Gui.Tooltip()
        public float speedBoost = 0.20f;

        @Comment("Hearts you have on an empty stomach (1 to 20, up to maxHealth).")
        @ConfigEntry.Gui.Tooltip()
        public int startingHealth = 3;

        @Comment("Heart limit from starting health and food combined. Other mods can add hearts above it.")
        @ConfigEntry.Gui.Tooltip()
        public int maxHealth = 30;

        @Comment("Food and drink slots (2 to 5). Only one can hold a drink.")
        @ConfigEntry.Gui.Tooltip()
        public int maxSlots = 3;

        @Comment("At 0.2, you can replace a food below 20% of its starting time. You can always replace it in the last minute.")
        @ConfigEntry.Gui.Tooltip()
        public float eatAgainPercentage = 0.2F;

        @Comment("An active drink boosts hearts from your whole meal and total healing. 0.1 adds 10%.")
        @ConfigEntry.Gui.Tooltip()
        public float drinkSlotFoodEffectivenessBonus = 0.10F;

        @Comment("Subtract the time skipped by sleep from food and drink timers.")
        @ConfigEntry.Gui.Tooltip()
        public boolean passTicksDuringNight = true;

        @Comment("Spend remaining food time when an action consumes hunger or causes exhaustion.")
        @ConfigEntry.Gui.Tooltip()
        public boolean convertHungerCosts = true;

        @Comment("Seconds to spend per hunger point (half a drumstick). Active slots share the cost. Set to 0 to turn it off.")
        @ConfigEntry.Gui.Tooltip()
        public float hungerSecondsPerPoint = 60f;

        @Comment("Seconds to spend per 4 exhaustion points from actions like sprinting and mining. Set to 0 to turn it off.")
        @ConfigEntry.Gui.Tooltip()
        public float exhaustionSecondsPerPoint = 10f;

        @Comment("Higher values reduce the cost as food wears off. At 0.5, a slot with a quarter of its time left pays half its share. At 0 it pays the full share.")
        @ConfigEntry.Gui.Tooltip()
        public float hungerConsumptionExponent = 0.5f;

        @Comment("Include the drink slot when splitting hunger and exhaustion costs.")
        @ConfigEntry.Gui.Tooltip()
        public boolean hungerConsumesDrinks = true;

        @Comment("These items use no slot and give no food bonus. Enter an item ID like minecraft:apple or a tag starting with #. The sol_valheim:excluded_foods tag also applies.")
        @ConfigEntry.Gui.Tooltip()
        public List<String> foodBlacklist = new ArrayList<>();

        @ConfigEntry.Gui.Excluded
        transient FoodExclusions.Rules exclusionRules;

        @Comment("""
                Edit the food by item ID, then run /sol_valheim reload.
                nutrition adds that many HP to max health, with a minimum of 2 HP (1 heart).

                Starting seconds = defaultTimer × nutrition × saturationModifier, with a minimum of 300.
                Bread (nutrition 5, defaultTimer 180) lasts 9 minutes at 0.6 or 18 minutes at 1.2.

                Regeneration per food or drink = nutrition × 0.1 × healthRegenModifier, limited to 0.25–2.
                Add the active foods and drink to a base of 0.25. With a drink, multiply by (1 + drinkSlotFoodEffectivenessBonus).
                Each heal gives that total / 20 HP. At the default interval (5 ticks), bread alone gives
                0.15 HP/second with healthRegenModifier = 1, or 0.25 HP/second with it set to 2.

                Set useStackFoodValues to false to use fixed values for every stack of this item.
                For Speed I lasting half the food timer, add {"ID": "minecraft:speed", "duration": 0.5, "amplifier": 1} to extraEffects.""")
        @ConfigEntry.Gui.Excluded
        public Map<String, FoodConfig> foodConfigs = new LinkedHashMap<>();

        public static final class FoodConfig implements ConfigData {
            public int nutrition;
            public float saturationModifier = 1f;
            public float healthRegenModifier = 1f;
            public boolean useStackFoodValues = true;
            public List<MobEffectConfig> extraEffects = new ArrayList<>();

            // Container slots retain the consumed ingredient's identity across reloads.
            @ConfigEntry.Gui.Excluded
            transient Item consumedItem;

            public FoodConfig copy() {
                var copy = new FoodConfig();
                copy.nutrition = nutrition;
                copy.saturationModifier = saturationModifier;
                copy.healthRegenModifier = healthRegenModifier;
                copy.useStackFoodValues = useStackFoodValues;
                copy.extraEffects = new ArrayList<>(extraEffects);
                copy.consumedItem = consumedItem;
                return copy;
            }

            public int getTime() {
                var time = (int) Math.min(Integer.MAX_VALUE, SOLValheim.Config.common.defaultTimer * 20.0 * saturationModifier * nutrition);
                return Math.max(time, 6000);
            }

            public int getHearts() {
                return Math.max(nutrition, 2);
            }

            public float getHealthRegen()
            {
                return Mth.clamp(nutrition * 0.10f * healthRegenModifier, 0.25f, 2f);
            }
        }

        public static final class MobEffectConfig implements ConfigData {
            @ConfigEntry.Gui.Tooltip()
            public String ID;

            @ConfigEntry.Gui.Tooltip()
            public float duration = 1f;

            @ConfigEntry.Gui.Tooltip()
            public int amplifier = 1;

            public Holder<MobEffect> getEffect() {
                var id = ID == null ? null : ResourceLocation.tryParse(ID);
                return id == null ? null : BuiltInRegistries.MOB_EFFECT.getHolder(net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.MOB_EFFECT, id)).orElse(null);
            }
        }

    }

    @Config(name = "client")
    public static final class Client implements ConfigData {
        @Comment("Use larger icons in the food bar.")
        @ConfigEntry.Gui.Tooltip
        public boolean useLargeIcons = true;

        @Comment("Show the time left as a bar. Turn off to show minutes or seconds.")
        @ConfigEntry.Gui.Tooltip
        public boolean useProgressBar = true;

        @Comment("Top slot border color, including opacity. Use the color picker in Display settings.")
        @ConfigEntry.ColorPicker(allowAlpha = true)
        @ConfigEntry.Gui.Tooltip
        public int slotBorderTopColor = 0x505000FF;

        @Comment("Bottom slot border color. Match the top color for a solid border.")
        @ConfigEntry.ColorPicker(allowAlpha = true)
        @ConfigEntry.Gui.Tooltip
        public int slotBorderBottomColor = 0x5028007F;

        @Comment("Use the position below. Choose Move food bar in the settings to place it.")
        @ConfigEntry.Gui.Tooltip
        public boolean customHudPosition = false;

        @Comment("Horizontal position with customHudPosition enabled. 0 is the left edge, 1 is the right.")
        @ConfigEntry.Gui.Excluded
        public float hudPositionX = 0.5f;

        @Comment("Vertical position with customHudPosition enabled. 0 is the top edge, 1 is the bottom.")
        @ConfigEntry.Gui.Excluded
        public float hudPositionY = 1f;
    }
}
