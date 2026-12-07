package com.solvalheimdungeon.variety;

import com.solvalheimdungeon.SolValheimDungeon;
import com.solvalheimdungeon.config.DungeonConfig;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;

public final class VarietyRewards {
    private static final String PREFIX = "variety/";
    public static final ResourceLocation IRONS_SPELL_POWER =
            ResourceLocation.fromNamespaceAndPath("irons_spellbooks", "spell_power");
    public static final ResourceLocation SPELL_ENGINE_POWER =
            ResourceLocation.fromNamespaceAndPath("spell_power", "generic");
    private static final ResourceLocation HEALTH = SolValheimDungeon.id(PREFIX + "health");
    private static final ResourceLocation DAMAGE = SolValheimDungeon.id(PREFIX + "damage");
    private static final ResourceLocation IRONS = SolValheimDungeon.id(PREFIX + "irons_spell_power");
    private static final ResourceLocation SPELL_ENGINE = SolValheimDungeon.id(PREFIX + "spell_engine_power");
    private static final Set<ResourceLocation> WARNED = new HashSet<>();

    public record Bonus(Holder<Attribute> attribute, AttributeModifier modifier) {}

    private VarietyRewards() {}

    public static Optional<Holder.Reference<Attribute>> attribute(ResourceLocation id) {
        return BuiltInRegistries.ATTRIBUTE.getHolder(id);
    }

    public static boolean ironsActive() {
        return DungeonConfig.VARIETY_IRONS.isEnabled()
                && attribute(IRONS_SPELL_POWER).isPresent();
    }

    public static boolean spellEngineActive() {
        return DungeonConfig.VARIETY_SPELL_ENGINE.isEnabled()
                && attribute(SPELL_ENGINE_POWER).isPresent();
    }

    public static List<Bonus> attributes(int tier) {
        Map<ResourceLocation, Bonus> bonuses = new LinkedHashMap<>();
        if (tier <= 0) {
            return List.of();
        }
        add(
                bonuses,
                Attributes.MAX_HEALTH,
                HEALTH,
                tier * DungeonConfig.VARIETY_HEALTH.getAsInt(),
                AttributeModifier.Operation.ADD_VALUE);
        add(
                bonuses,
                Attributes.ATTACK_DAMAGE,
                DAMAGE,
                tier * DungeonConfig.VARIETY_DAMAGE.getAsInt() / 100.0,
                AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
        if (DungeonConfig.VARIETY_IRONS.isEnabled()) {
            attribute(IRONS_SPELL_POWER)
                    .ifPresent(holder -> add(
                            bonuses,
                            holder,
                            IRONS,
                            tier * DungeonConfig.VARIETY_IRONS_POWER.getAsInt() / 100.0,
                            AttributeModifier.Operation.ADD_MULTIPLIED_BASE));
        }
        if (DungeonConfig.VARIETY_SPELL_ENGINE.isEnabled()) {
            attribute(SPELL_ENGINE_POWER)
                    .ifPresent(holder -> add(
                            bonuses,
                            holder,
                            SPELL_ENGINE,
                            tier * DungeonConfig.VARIETY_SPELL_ENGINE_POWER.getAsInt() / 100.0,
                            AttributeModifier.Operation.ADD_MULTIPLIED_BASE));
        }
        for (VarietyEntries.AttributeBonus bonus : VarietyEntries.attributesPerTier()) {
            addExtra(bonuses, bonus, bonus.amount() * tier);
        }
        for (VarietyEntries.AttributeBonus bonus : VarietyEntries.attributesAtTier()) {
            if (tier >= bonus.tier()) {
                addExtra(bonuses, bonus, bonus.amount());
            }
        }
        return List.copyOf(bonuses.values());
    }

    public static Map<Holder<MobEffect>, Integer> effects(int tier) {
        Map<Holder<MobEffect>, Integer> effects = new LinkedHashMap<>();
        for (VarietyEntries.EffectBonus bonus : VarietyEntries.effects()) {
            if (tier < bonus.tier()) {
                continue;
            }
            Optional<Holder.Reference<MobEffect>> effect = BuiltInRegistries.MOB_EFFECT.getHolder(bonus.effect());
            if (effect.isEmpty()) {
                warn(bonus.effect(), "effect");
                continue;
            }
            effects.merge(effect.get(), bonus.amplifier(), Math::max);
        }
        return effects;
    }

    public static void applyAttributes(ServerPlayer player, int tier, boolean scaleHealth) {
        float oldMax = player.getMaxHealth();
        Map<ResourceLocation, Bonus> wanted = new LinkedHashMap<>();
        for (Bonus bonus : attributes(tier)) {
            wanted.put(bonus.modifier().id(), bonus);
        }
        BuiltInRegistries.ATTRIBUTE.holders().forEach(holder -> {
            AttributeInstance instance = player.getAttribute(holder);
            if (instance == null) {
                return;
            }
            for (AttributeModifier modifier : List.copyOf(instance.getModifiers())) {
                if (!isOurs(modifier.id())) {
                    continue;
                }
                Bonus bonus = wanted.get(modifier.id());
                if (bonus == null
                        || !bonus.attribute().is(holder.key())
                        || !bonus.modifier().equals(modifier)) {
                    instance.removeModifier(modifier.id());
                }
            }
        });
        for (Bonus bonus : wanted.values()) {
            AttributeInstance instance = player.getAttribute(bonus.attribute());
            if (instance != null && instance.getModifier(bonus.modifier().id()) == null) {
                instance.addPermanentModifier(bonus.modifier());
            }
        }
        float newMax = player.getMaxHealth();
        if (scaleHealth && newMax > oldMax && oldMax > 0) {
            player.setHealth(player.getHealth() * newMax / oldMax);
        } else if (player.getHealth() > newMax) {
            player.setHealth(newMax);
        }
    }

    public static void applyEffects(ServerPlayer player, VarietyData data, int tier) {
        Map<Holder<MobEffect>, Integer> wanted = effects(tier);
        if (wanted.isEmpty() && data.appliedEffects().isEmpty()) {
            return;
        }
        Set<ResourceLocation> wantedIds = new HashSet<>();
        for (Holder<MobEffect> effect : wanted.keySet()) {
            effect.unwrapKey().ifPresent(key -> wantedIds.add(key.location()));
        }
        for (ResourceLocation id : new ArrayList<>(data.appliedEffects())) {
            if (wantedIds.contains(id)) {
                continue;
            }
            BuiltInRegistries.MOB_EFFECT.getHolder(id).ifPresent(effect -> {
                MobEffectInstance current = player.getEffect(effect);
                if (current != null && current.isInfiniteDuration()) {
                    player.removeEffect(effect);
                }
            });
            data.appliedEffects().remove(id);
        }
        wanted.forEach((effect, amplifier) -> {
            MobEffectInstance current = player.getEffect(effect);
            if (current == null
                    || current.getAmplifier() < amplifier
                    || current.getAmplifier() == amplifier && !current.isInfiniteDuration()) {
                player.addEffect(new MobEffectInstance(
                        effect, MobEffectInstance.INFINITE_DURATION, amplifier, true, false, true));
            }
            effect.unwrapKey().ifPresent(key -> data.appliedEffects().add(key.location()));
        });
    }

    private static boolean isOurs(ResourceLocation id) {
        return id.getNamespace().equals(SolValheimDungeon.MOD_ID)
                && id.getPath().startsWith(PREFIX);
    }

    private static void addExtra(
            Map<ResourceLocation, Bonus> bonuses, VarietyEntries.AttributeBonus bonus, double amount) {
        Optional<Holder.Reference<Attribute>> attribute = attribute(bonus.attribute());
        if (attribute.isEmpty()) {
            warn(bonus.attribute(), "attribute");
            return;
        }
        ResourceLocation id =
                SolValheimDungeon.id(PREFIX + "extra/" + bonus.attribute().getNamespace() + "/"
                        + bonus.attribute().getPath() + "/" + bonus.operation().getSerializedName());
        add(bonuses, attribute.get(), id, amount, bonus.operation());
    }

    private static void add(
            Map<ResourceLocation, Bonus> bonuses,
            Holder<Attribute> attribute,
            ResourceLocation id,
            double amount,
            AttributeModifier.Operation operation) {
        Bonus previous = bonuses.get(id);
        double total = amount + (previous == null ? 0 : previous.modifier().amount());
        if (total == 0) {
            bonuses.remove(id);
            return;
        }
        bonuses.put(id, new Bonus(attribute, new AttributeModifier(id, total, operation)));
    }

    private static void warn(ResourceLocation id, String kind) {
        synchronized (WARNED) {
            if (WARNED.add(id)) {
                SolValheimDungeon.LOGGER.warn("Food variety: unknown {} {} in the config, skipping it", kind, id);
            }
        }
    }
}
