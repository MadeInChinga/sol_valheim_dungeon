package com.solvalheimdungeon.network;

import com.solvalheimdungeon.SolValheimDungeon;
import io.netty.buffer.ByteBuf;
import java.util.List;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

public record VarietyPayload(List<ResourceLocation> tried, Event event) implements CustomPacketPayload {
    public enum Event {
        SYNC,
        NEW_FOOD,
        TIER
    }

    public static final Type<VarietyPayload> TYPE = new Type<>(SolValheimDungeon.id("variety"));
    private static final StreamCodec<ByteBuf, Event> EVENT_CODEC = ByteBufCodecs.VAR_INT.map(
            index -> Event.values()[Math.clamp(index, 0, Event.values().length - 1)], Event::ordinal);
    public static final StreamCodec<ByteBuf, VarietyPayload> CODEC = StreamCodec.composite(
            ResourceLocation.STREAM_CODEC.apply(ByteBufCodecs.list()),
            VarietyPayload::tried,
            EVENT_CODEC,
            VarietyPayload::event,
            VarietyPayload::new);

    @Override
    public Type<VarietyPayload> type() {
        return TYPE;
    }
}
