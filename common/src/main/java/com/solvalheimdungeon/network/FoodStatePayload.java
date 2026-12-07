package com.solvalheimdungeon.network;

import com.solvalheimdungeon.SolValheimDungeon;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

public record FoodStatePayload(CompoundTag data) implements CustomPacketPayload {
    public static final Type<FoodStatePayload> TYPE = new Type<>(SolValheimDungeon.id("food_state"));
    public static final StreamCodec<FriendlyByteBuf, FoodStatePayload> CODEC = ByteBufCodecs.COMPOUND_TAG
            .map(FoodStatePayload::new, FoodStatePayload::data)
            .cast();

    @Override
    public Type<FoodStatePayload> type() {
        return TYPE;
    }
}
