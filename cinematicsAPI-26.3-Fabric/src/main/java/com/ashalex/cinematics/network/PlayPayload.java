package com.ashalex.cinematics.network;

import com.ashalex.cinematics.CinematicsMod;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

import java.util.Optional;

public record PlayPayload(Tag data) implements CustomPacketPayload {

    public static final Type<PlayPayload> TYPE = new Type<>(CinematicsMod.id("play"));
    public static final StreamCodec<RegistryFriendlyByteBuf, PlayPayload> STREAM_CODEC =
            StreamCodec.composite(ByteBufCodecs.TAG, PlayPayload::data, PlayPayload::new);

    public static PlayPayload of(PlayData data, HolderLookup.Provider registries) {
        return new PlayPayload(PlayData.CODEC.encodeStart(registries.createSerializationContext(NbtOps.INSTANCE), data).getOrThrow());
    }

    public Optional<PlayData> read(HolderLookup.Provider registries) {
        return PlayData.CODEC.parse(registries.createSerializationContext(NbtOps.INSTANCE), data)
                .resultOrPartial(problem -> CinematicsMod.LOGGER.warn("Part of a cinematic from the server was ignored: {}", problem));
    }

    @Override
    public Type<PlayPayload> type() {
        return TYPE;
    }
}
