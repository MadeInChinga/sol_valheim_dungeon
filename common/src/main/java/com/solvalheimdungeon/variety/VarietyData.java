package com.solvalheimdungeon.variety;

import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Set;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;

public final class VarietyData {
    private static final String KEY = "variety";
    private static final String TRIED = "tried";
    private static final String EFFECTS = "effects";
    // Where Spice of Life: Carrot Edition 1.21.1 kept its list inside the player's save
    private static final String NEOFORGE_ATTACHMENTS = "neoforge:attachments";
    private static final String CARROT_ATTACHMENT = "solcarrot:food";
    private static final String CARROT_LIST = "foodList";

    private final Set<ResourceLocation> tried = new LinkedHashSet<>();
    private final Set<ResourceLocation> appliedEffects = new LinkedHashSet<>();
    private int importedFromCarrot;
    private int countRevision = -1;
    private int count;

    public Set<ResourceLocation> tried() {
        return Collections.unmodifiableSet(tried);
    }

    public boolean contains(ResourceLocation id) {
        return tried.contains(id);
    }

    boolean add(ResourceLocation id) {
        if (!tried.add(id)) {
            return false;
        }
        countRevision = -1;
        return true;
    }

    public void setTried(Collection<ResourceLocation> ids) {
        tried.clear();
        tried.addAll(ids);
        countRevision = -1;
    }

    Set<ResourceLocation> appliedEffects() {
        return appliedEffects;
    }

    void copyFrom(VarietyData other, boolean keepTried, boolean keepEffects) {
        tried.clear();
        appliedEffects.clear();
        if (keepTried) {
            tried.addAll(other.tried);
        }
        if (keepEffects) {
            appliedEffects.addAll(other.appliedEffects);
        }
        countRevision = -1;
    }

    int cachedCount(int revision) {
        return countRevision == revision ? count : -1;
    }

    void cacheCount(int revision, int value) {
        countRevision = revision;
        count = value;
    }

    int takeImportedFromCarrot() {
        int imported = importedFromCarrot;
        importedFromCarrot = 0;
        return imported;
    }

    public void save(CompoundTag modData) {
        CompoundTag data = new CompoundTag();
        data.put(TRIED, write(tried));
        data.put(EFFECTS, write(appliedEffects));
        modData.put(KEY, data);
    }

    // Fall back to Carrot Edition's saved food list on first load since NeoForge drops removed mod data on the next
    // save
    public void load(CompoundTag modData, CompoundTag playerData) {
        tried.clear();
        appliedEffects.clear();
        countRevision = -1;
        if (modData.contains(KEY, Tag.TAG_COMPOUND)) {
            CompoundTag data = modData.getCompound(KEY);
            read(data.getList(TRIED, Tag.TAG_STRING), tried);
            read(data.getList(EFFECTS, Tag.TAG_STRING), appliedEffects);
            return;
        }
        ListTag carrot = playerData
                .getCompound(NEOFORGE_ATTACHMENTS)
                .getCompound(CARROT_ATTACHMENT)
                .getList(CARROT_LIST, Tag.TAG_STRING);
        read(carrot, tried);
        importedFromCarrot = tried.size();
    }

    private static ListTag write(Set<ResourceLocation> ids) {
        ListTag list = new ListTag();
        for (ResourceLocation id : ids) {
            list.add(StringTag.valueOf(id.toString()));
        }
        return list;
    }

    private static void read(ListTag list, Set<ResourceLocation> into) {
        for (int i = 0; i < list.size(); i++) {
            ResourceLocation id = ResourceLocation.tryParse(list.getString(i));
            if (id != null) {
                into.add(id);
            }
        }
    }
}
