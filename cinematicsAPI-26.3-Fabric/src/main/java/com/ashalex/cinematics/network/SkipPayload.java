package com.ashalex.cinematics.network;

import com.ashalex.cinematics.CinematicsMod;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

public record SkipPayload(int id) implements CustomPacketPayload {

    public static final Type<SkipPayload> TYPE = new Type<>(CinematicsMod.id("skip"));
    public static final StreamCodec<RegistryFriendlyByteBuf, SkipPayload> STREAM_CODEC =
            StreamCodec.composite(ByteBufCodecs.VAR_INT, SkipPayload::id, SkipPayload::new);

    @Override
    public Type<SkipPayload> type() {
        return TYPE;
    }
}
