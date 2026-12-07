package com.solvalheimdungeon.food;

import com.solvalheimdungeon.SolValheimDungeon;
import com.solvalheimdungeon.config.DungeonConfig;
import com.solvalheimdungeon.mixin.LivingEntityAccessor;
import com.solvalheimdungeon.network.FoodStatePayload;
import com.solvalheimdungeon.network.VarietyPayload;
import com.solvalheimdungeon.platform.Platform;
import com.solvalheimdungeon.variety.VarietyLogic;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

public final class FoodLogic {
    public static final ResourceLocation BASE_HEALTH = SolValheimDungeon.id("base_health");
    public static final ResourceLocation FOOD_HEALTH = SolValheimDungeon.id("food_health");
    // Legacy modifier left on players by Spice of Life: Valheim Reforged
    private static final ResourceLocation REFORGED_HEALTH = ResourceLocation.withDefaultNamespace("sol_health_boost");
    public static final int REFRESH_WINDOW = 600;
    private static final int SPOILED_COOLDOWN = 600;
    private static final float SLICE_HEAL = 4;
    private static final int MIN_REGEN_INTERVAL = 10;
    private static final int SYNC_INTERVAL = 20;
    private static final List<ResourceLocation> SATURATION_EFFECTS = List.of(
            ResourceLocation.fromNamespaceAndPath("farmersdelight", "nourishment"),
            ResourceLocation.fromNamespaceAndPath("farmersdelight", "comfort"),
            ResourceLocation.withDefaultNamespace("saturation"));

    private FoodLogic() {}

    public static FoodSlots slots(Player player) {
        return ((FoodHolder) player).sol_valheim_dungeon$slots();
    }

    @Nullable
    public static FoodProperties food(ItemStack stack, @Nullable LivingEntity entity) {
        return stack.isEmpty() ? null : Platform.foodProperties(stack, entity);
    }

    public static boolean isExempt(ItemStack stack) {
        return stack.is(FoodTags.SPOILED) || stack.is(FoodTags.NOT_FOOD) || stack.is(FoodTags.ALWAYS_EDIBLE);
    }

    public static boolean canEat(Player player, ItemStack stack) {
        if (food(stack, player) == null || isExempt(stack)) {
            return true;
        }
        FoodSlots slots = slots(player);
        FoodSlots.Slot slot = slots.find(stack.getItem());
        if (slot != null) {
            return DungeonConfig.ALLOW_EARLY_REFRESH.isEnabled() || slot.ticksLeft() <= REFRESH_WINDOW;
        }
        return slots.firstEmpty() != null;
    }

    // Expects a copy of the stack taken before it was consumed
    public static void onEaten(ServerPlayer player, ItemStack eaten) {
        FoodProperties food = food(eaten, player);
        if (food == null || eaten.is(FoodTags.NOT_FOOD)) {
            return;
        }
        VarietyLogic.onEaten(player, eaten);

        FoodSlots slots = slots(player);
        if (eaten.is(FoodTags.SPOILED)) {
            player.getCooldowns().addCooldown(eaten.getItem(), SPOILED_COOLDOWN);
            player.hurt(player.damageSources().starve(), 1);
            slots.clear();
            applyAttributes(player);
            syncSlots(player);
            return;
        }

        FoodSlots.Slot slot = slots.find(eaten.getItem());
        boolean refresh = slot != null;
        if (slot == null) {
            slot = slots.firstEmpty();
        }
        // Only null for always-edible food when all slots are full, so just let vanilla effects apply
        if (slot != null) {
            FoodValues values = FoodValues.of(eaten, food);
            slot.fill(eaten, values);
            applyAttributes(player);
            if (!refresh || DungeonConfig.REFRESH_HEALS.isEnabled()) {
                player.setHealth(player.getHealth() + values.nutrition());
            }
            syncSlots(player);
        }
        if (!DungeonConfig.ALLOW_SATURATION.isEnabled()) {
            for (ResourceLocation id : SATURATION_EFFECTS) {
                BuiltInRegistries.MOB_EFFECT.getHolder(id).ifPresent(player::removeEffect);
            }
        }
    }

    public static void onSliceEaten(ServerPlayer player) {
        player.setHealth(player.getHealth() + SLICE_HEAL);
    }

    public static void serverTick(ServerPlayer player) {
        // Keep timers frozen while dead since respawning clears the slots anyway
        if (!player.isAlive()) {
            return;
        }

        FoodSlots slots = slots(player);
        boolean emptied = false;
        for (FoodSlots.Slot slot : slots.all()) {
            if (slot.isEmpty()) {
                continue;
            }
            slot.setTicksLeft(slot.ticksLeft() - 1);
            if (slot.ticksLeft() <= 0) {
                warnEmptySlot(player);
                slot.clear();
                emptied = true;
            }
        }
        if (emptied) {
            applyAttributes(player);
            syncSlots(player);
        } else if (slots.hasFood() && player.tickCount % SYNC_INTERVAL == 0) {
            syncSlots(player);
        }
        regenerate(player, slots);
        VarietyLogic.tick(player);
    }

    // Tick down locally between server syncs for a smooth HUD without ever clearing a slot
    public static void clientTick(Player player) {
        for (FoodSlots.Slot slot : slots(player).all()) {
            if (!slot.isEmpty() && slot.ticksLeft() > 1) {
                slot.setTicksLeft(slot.ticksLeft() - 1);
            }
        }
    }

    public static void nightSkipped(ServerLevel level) {
        if (!DungeonConfig.SLEEP_DEPLETION.isEnabled()) {
            return;
        }
        for (ServerPlayer player : level.players()) {
            if (!player.isAlive()) {
                continue;
            }
            for (FoodSlots.Slot slot : slots(player).all()) {
                if (!slot.isEmpty() && slot.ticksLeft() >= 2) {
                    slot.setTicksLeft((int) Math.ceil(slot.ticksLeft() * 0.5));
                }
            }
            syncSlots(player);
        }
    }

    public static void clone(Player original, Player player, boolean death) {
        FoodSlots slots = slots(player);
        if (death) {
            slots.clear();
        } else {
            slots.copyFrom(slots(original));
        }
        VarietyLogic.clone(original, player, death);
        applyAttributes(player);
        // Vanilla restores health before our modifiers apply, which caps it at default max health
        player.setHealth(death ? player.getMaxHealth() : original.getHealth());
    }

    public static void login(ServerPlayer player) {
        removeReforgedHealth(player);
        VarietyLogic.login(player);
        syncAll(player);
    }

    public static void syncAll(ServerPlayer player) {
        applyAttributes(player);
        syncSlots(player);
        VarietyLogic.sync(player, VarietyPayload.Event.SYNC);
    }

    public static void rulesChanged(MinecraftServer server) {
        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            applyAttributes(player);
        }
        VarietyLogic.rulesChanged(server);
    }

    public static void syncSlots(ServerPlayer player) {
        Platform.send(player, new FoodStatePayload(slots(player).save(player.registryAccess())));
    }

    public static void applyAttributes(Player player) {
        AttributeInstance maxHealth = player.getAttribute(Attributes.MAX_HEALTH);
        if (maxHealth == null) {
            return;
        }
        int baseHealth = DungeonConfig.BASE_HEALTH.getAsInt();
        double defaultMax = Attributes.MAX_HEALTH.value().getDefaultValue();
        double food = Math.min(
                DungeonConfig.TOTAL_HEALTH.getAsInt() - baseHealth,
                slots(player).healthBoost());
        setModifier(maxHealth, BASE_HEALTH, baseHealth - defaultMax);
        setModifier(maxHealth, FOOD_HEALTH, food);
        if (player.getHealth() > player.getMaxHealth()) {
            player.setHealth(player.getMaxHealth());
        }
    }

    private static void regenerate(ServerPlayer player, FoodSlots slots) {
        if (DungeonConfig.DISABLE_REGENERATION.isEnabled()) {
            return;
        }
        long sinceDamage =
                player.level().getGameTime() - ((LivingEntityAccessor) player).sol_valheim_dungeon$lastDamageStamp();
        if (sinceDamage < DungeonConfig.regenCooldown()) {
            slots.regenCounter = 0;
            return;
        }
        if (player.getHealth() >= player.getMaxHealth()) {
            return;
        }
        int interval = Math.max(DungeonConfig.BASE_REGEN_RATE.getAsInt() - slots.regenTicks(), MIN_REGEN_INTERVAL);
        if (++slots.regenCounter >= interval) {
            slots.regenCounter = 0;
            player.heal(1);
        }
    }

    private static void warnEmptySlot(ServerPlayer player) {
        if (DungeonConfig.TIMEOUT_DAMAGE.isEnabled()) {
            player.hurt(player.damageSources().starve(), 1);
        }
        if (DungeonConfig.TIMEOUT_MESSAGE.isEnabled()) {
            player.displayClientMessage(
                    Component.translatable("message.sol_valheim_dungeon.empty_slot")
                            .withStyle(ChatFormatting.YELLOW),
                    true);
        }
        if (DungeonConfig.TIMEOUT_SOUND.isEnabled()) {
            ResourceLocation sound = ResourceLocation.tryParse(DungeonConfig.TIMEOUT_SOUND_ID.get());
            if (sound != null) {
                BuiltInRegistries.SOUND_EVENT
                        .getHolder(sound)
                        .ifPresent(holder -> player.level()
                                .playSound(null, player.blockPosition(), holder.value(), SoundSource.PLAYERS, 1, 1));
            }
        }
    }

    private static void setModifier(AttributeInstance attribute, ResourceLocation id, double amount) {
        AttributeModifier current = attribute.getModifier(id);
        if (current != null
                && current.amount() == amount
                && current.operation() == AttributeModifier.Operation.ADD_VALUE) {
            return;
        }
        attribute.removeModifier(id);
        if (amount != 0) {
            attribute.addPermanentModifier(new AttributeModifier(id, amount, AttributeModifier.Operation.ADD_VALUE));
        }
    }

    // Reforged persisted its food bonus and shifted base max health, so reset it back to vanilla
    private static void removeReforgedHealth(ServerPlayer player) {
        AttributeInstance maxHealth = player.getAttribute(Attributes.MAX_HEALTH);
        if (maxHealth == null || maxHealth.getModifier(REFORGED_HEALTH) == null) {
            return;
        }
        maxHealth.removeModifier(REFORGED_HEALTH);
        maxHealth.setBaseValue(Attributes.MAX_HEALTH.value().getDefaultValue());
        SolValheimDungeon.LOGGER.info(
                "Removed the Spice of Life: Valheim Reforged health bonus from {}",
                player.getGameProfile().getName());
    }
}
