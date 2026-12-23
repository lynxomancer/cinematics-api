package com.ashalex.cinematics;

import com.ashalex.cinematics.data.CinematicLibrary;
import com.ashalex.cinematics.network.ControlPayload;
import com.ashalex.cinematics.network.PlayPayload;
import com.ashalex.cinematics.network.SkipPayload;
import com.ashalex.cinematics.server.CinematicsCommand;
import com.ashalex.cinematics.server.ServerCinematics;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.resource.v1.ResourceLoader;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.PackType;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class CinematicsMod implements ModInitializer {

    public static final String MOD_ID = "cinematics";
    public static final Logger LOGGER = LoggerFactory.getLogger("Cinematics API");

    public static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(MOD_ID, path);
    }

    @Override
    public void onInitialize() {
        PayloadTypeRegistry.clientboundPlay().register(PlayPayload.TYPE, PlayPayload.STREAM_CODEC);
        PayloadTypeRegistry.clientboundPlay().register(ControlPayload.TYPE, ControlPayload.STREAM_CODEC);
        PayloadTypeRegistry.serverboundPlay().register(SkipPayload.TYPE, SkipPayload.STREAM_CODEC);

        ResourceLoader.get(PackType.SERVER_DATA).registerReloadListener(id("cinematics"), CinematicLibrary.INSTANCE);
        CommandRegistrationCallback.EVENT.register((dispatcher, context, selection) -> CinematicsCommand.register(dispatcher));
        ServerCinematics.register();
    }
}
