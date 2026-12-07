package com.solvalheimdungeon.food;

import java.util.List;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

public final class FoodSlots {
    public static final int COUNT = 3;

    private final List<Slot> slots = List.of(new Slot(), new Slot(), new Slot());
    int regenCounter;

    public static final class Slot {
        private ItemStack stack = ItemStack.EMPTY;
        private int ticksLeft;
        private float healthBoost;
        private int regenTicks;

        public boolean isEmpty() {
            return stack.isEmpty();
        }

        public ItemStack stack() {
            return stack;
        }

        public int ticksLeft() {
            return ticksLeft;
        }

        public float healthBoost() {
            return healthBoost;
        }

        public int regenTicks() {
            return regenTicks;
        }

        void fill(ItemStack eaten, FoodValues values) {
            stack = eaten.copyWithCount(1);
            ticksLeft = values.durationTicks();
            healthBoost = values.healthBoost();
            regenTicks = values.regenTicks();
        }

        void setTicksLeft(int ticks) {
            ticksLeft = ticks;
        }

        void clear() {
            stack = ItemStack.EMPTY;
            ticksLeft = 0;
            healthBoost = 0;
            regenTicks = 0;
        }

        private void copyFrom(Slot other) {
            stack = other.stack.copy();
            ticksLeft = other.ticksLeft;
            healthBoost = other.healthBoost;
            regenTicks = other.regenTicks;
        }
    }

    public List<Slot> all() {
        return slots;
    }

    @Nullable
    public Slot find(Item item) {
        for (Slot slot : slots) {
            if (!slot.isEmpty() && slot.stack.is(item)) {
                return slot;
            }
        }
        return null;
    }

    // Fill from the last slot backward to match Spice of Life: Valheim Reforged
    @Nullable
    public Slot firstEmpty() {
        for (int i = COUNT - 1; i >= 0; i--) {
            if (slots.get(i).isEmpty()) {
                return slots.get(i);
            }
        }
        return null;
    }

    public boolean hasFood() {
        return slots.stream().anyMatch(slot -> !slot.isEmpty());
    }

    public float healthBoost() {
        float total = 0;
        for (Slot slot : slots) {
            total += slot.healthBoost;
        }
        return total;
    }

    public int regenTicks() {
        int total = 0;
        for (Slot slot : slots) {
            total += slot.regenTicks;
        }
        return total;
    }

    public void clear() {
        slots.forEach(Slot::clear);
        regenCounter = 0;
    }

    public void copyFrom(FoodSlots other) {
        for (int i = 0; i < COUNT; i++) {
            slots.get(i).copyFrom(other.slots.get(i));
        }
    }

    public CompoundTag save(HolderLookup.Provider registries) {
        ListTag list = new ListTag();
        for (Slot slot : slots) {
            CompoundTag entry = new CompoundTag();
            entry.put("item", slot.stack.saveOptional(registries));
            entry.putInt("ticks", slot.ticksLeft);
            entry.putFloat("health", slot.healthBoost);
            entry.putInt("regen", slot.regenTicks);
            list.add(entry);
        }
        CompoundTag tag = new CompoundTag();
        tag.put("slots", list);
        return tag;
    }

    public void load(CompoundTag tag, HolderLookup.Provider registries) {
        ListTag list = tag.getList("slots", Tag.TAG_COMPOUND);
        for (int i = 0; i < COUNT; i++) {
            Slot slot = slots.get(i);
            slot.clear();
            if (i >= list.size()) {
                continue;
            }
            CompoundTag entry = list.getCompound(i);
            ItemStack stack = ItemStack.parseOptional(registries, entry.getCompound("item"));
            int ticks = entry.getInt("ticks");
            // Drop removed items or expired timers when loading
            if (stack.isEmpty() || ticks <= 0) {
                continue;
            }
            slot.stack = stack;
            slot.ticksLeft = ticks;
            slot.healthBoost = Math.max(0, entry.getFloat("health"));
            slot.regenTicks = Math.max(0, entry.getInt("regen"));
        }
    }
}
