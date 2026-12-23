package com.ashalex.cinematics.network;

import com.ashalex.cinematics.CinematicsMod;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

public record ControlPayload(int id, String action, float value) implements CustomPacketPayload {

    public static final String STOP = "stop";
    public static final String RELEASE = "release";
    public static final String SYNC = "sync";

    public static final Type<ControlPayload> TYPE = new Type<>(CinematicsMod.id("control"));
    public static final StreamCodec<RegistryFriendlyByteBuf, ControlPayload> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, ControlPayload::id,
            ByteBufCodecs.STRING_UTF8, ControlPayload::action,
            ByteBufCodecs.FLOAT, ControlPayload::value,
            ControlPayload::new);

    @Override
    public Type<ControlPayload> type() {
        return TYPE;
    }
}
