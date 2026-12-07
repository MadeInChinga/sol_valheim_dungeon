package com.solvalheimdungeon.variety;

import com.solvalheimdungeon.config.DungeonConfig;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.regex.Pattern;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

public final class VarietyEntries {
    private static final Pattern FILTER = Pattern.compile("#?[a-z0-9_.\\-/:*]+");

    public record AttributeBonus(
            int tier, ResourceLocation attribute, double amount, AttributeModifier.Operation operation) {}

    public record EffectBonus(int tier, ResourceLocation effect, int amplifier) {}

    private record Cache<T>(List<String> source, T parsed) {}

    private static volatile Cache<List<Integer>> tiers;
    private static volatile Cache<List<Predicate<ItemStack>>> whitelist;
    private static volatile Cache<List<Predicate<ItemStack>>> blacklist;
    private static volatile Cache<List<AttributeBonus>> perTier;
    private static volatile Cache<List<AttributeBonus>> atTier;
    private static volatile Cache<List<EffectBonus>> effects;

    private VarietyEntries() {}

    public static boolean isTier(String entry) {
        return parseTier(entry) > 0;
    }

    public static boolean isFilter(String entry) {
        String trimmed = entry.trim();
        if (trimmed.startsWith("#")) {
            return ResourceLocation.tryParse(trimmed.substring(1)) != null;
        }
        return FILTER.matcher(trimmed).matches();
    }

    public static boolean isAttributePerTier(String entry) {
        return parseAttribute(entry, false) != null;
    }

    public static boolean isAttributeAtTier(String entry) {
        return parseAttribute(entry, true) != null;
    }

    public static boolean isEffect(String entry) {
        return parseEffect(entry) != null;
    }

    public static List<Integer> tiers() {
        return cached(
                tiers,
                DungeonConfig.VARIETY_TIERS.get(),
                source -> source.stream()
                        .map(VarietyEntries::parseTier)
                        .filter(tier -> tier > 0)
                        .distinct()
                        .sorted()
                        .toList(),
                cache -> tiers = cache);
    }

    public static boolean allowed(ItemStack stack) {
        List<Predicate<ItemStack>> only = cached(
                whitelist, DungeonConfig.VARIETY_WHITELIST.get(), VarietyEntries::filters, cache -> whitelist = cache);
        if (!only.isEmpty()) {
            return only.stream().anyMatch(filter -> filter.test(stack));
        }
        List<Predicate<ItemStack>> never = cached(
                blacklist, DungeonConfig.VARIETY_BLACKLIST.get(), VarietyEntries::filters, cache -> blacklist = cache);
        return never.stream().noneMatch(filter -> filter.test(stack));
    }

    public static List<AttributeBonus> attributesPerTier() {
        return cached(
                perTier,
                DungeonConfig.VARIETY_ATTRIBUTES_PER_TIER.get(),
                source -> parseAll(source, entry -> parseAttribute(entry, false)),
                cache -> perTier = cache);
    }

    public static List<AttributeBonus> attributesAtTier() {
        return cached(
                atTier,
                DungeonConfig.VARIETY_ATTRIBUTES_AT_TIER.get(),
                source -> parseAll(source, entry -> parseAttribute(entry, true)),
                cache -> atTier = cache);
    }

    public static List<EffectBonus> effects() {
        return cached(
                effects,
                DungeonConfig.VARIETY_EFFECTS.get(),
                source -> parseAll(source, VarietyEntries::parseEffect),
                cache -> effects = cache);
    }

    @Nullable
    static AttributeBonus parseAttribute(String entry, boolean withTier) {
        String[] parts = entry.trim().split("\\s+");
        int first = withTier ? 1 : 0;
        if (parts.length < first + 2 || parts.length > first + 3) {
            return null;
        }
        int tier = withTier ? parseTier(parts[0]) : 0;
        ResourceLocation attribute = ResourceLocation.tryParse(parts[first]);
        Double amount = parseAmount(parts[first + 1]);
        AttributeModifier.Operation operation =
                parts.length > first + 2 ? parseOperation(parts[first + 2]) : AttributeModifier.Operation.ADD_VALUE;
        if (withTier && tier <= 0 || attribute == null || amount == null || operation == null) {
            return null;
        }
        return new AttributeBonus(tier, attribute, amount, operation);
    }

    @Nullable
    static EffectBonus parseEffect(String entry) {
        String[] parts = entry.trim().split("\\s+");
        if (parts.length < 2 || parts.length > 3) {
            return null;
        }
        int tier = parseTier(parts[0]);
        ResourceLocation effect = ResourceLocation.tryParse(parts[1]);
        int level = parts.length == 3 ? parseTier(parts[2]) : 1;
        if (tier <= 0 || effect == null || level <= 0 || level > 256) {
            return null;
        }
        return new EffectBonus(tier, effect, level - 1);
    }

    private static int parseTier(String text) {
        try {
            return Integer.parseInt(text.trim());
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    @Nullable
    private static Double parseAmount(String text) {
        boolean percent = text.endsWith("%");
        try {
            double value = Double.parseDouble(percent ? text.substring(0, text.length() - 1) : text);
            if (!Double.isFinite(value)) {
                return null;
            }
            return percent ? value / 100 : value;
        } catch (NumberFormatException e) {
            return null;
        }
    }

    @Nullable
    private static AttributeModifier.Operation parseOperation(String text) {
        String name = text.toLowerCase(Locale.ROOT);
        for (AttributeModifier.Operation operation : AttributeModifier.Operation.values()) {
            if (operation.getSerializedName().equals(name)) {
                return operation;
            }
        }
        return null;
    }

    private static List<Predicate<ItemStack>> filters(List<String> source) {
        List<Predicate<ItemStack>> filters = new ArrayList<>();
        for (String entry : source) {
            String trimmed = entry.trim();
            if (trimmed.startsWith("#")) {
                ResourceLocation id = ResourceLocation.tryParse(trimmed.substring(1));
                if (id != null) {
                    TagKey<Item> tag = TagKey.create(Registries.ITEM, id);
                    filters.add(stack -> stack.is(tag));
                }
            } else {
                Pattern glob = glob(trimmed);
                filters.add(stack -> glob.matcher(
                                BuiltInRegistries.ITEM.getKey(stack.getItem()).toString())
                        .matches());
            }
        }
        return List.copyOf(filters);
    }

    private static Pattern glob(String text) {
        StringBuilder pattern = new StringBuilder();
        for (String part : text.split("\\*", -1)) {
            pattern.append(Pattern.quote(part)).append(".*");
        }
        return Pattern.compile(pattern.substring(0, pattern.length() - 2));
    }

    private static <T> List<T> parseAll(List<String> source, Function<String, T> parser) {
        List<T> parsed = new ArrayList<>();
        for (String entry : source) {
            T value = parser.apply(entry);
            if (value != null) {
                parsed.add(value);
            }
        }
        return List.copyOf(parsed);
    }

    // Slate Config swaps in a new list object whenever a value changes, so the list identity is the cache key
    private static <T> T cached(
            @Nullable Cache<T> cache, List<String> source, Function<List<String>, T> parser, Consumer<Cache<T>> store) {
        if (cache != null && cache.source() == source) {
            return cache.parsed();
        }
        T parsed = parser.apply(source);
        store.accept(new Cache<>(source, parsed));
        return parsed;
    }
}
