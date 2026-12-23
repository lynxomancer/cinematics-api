package com.ashalex.cinematics.client;

import com.ashalex.cinematics.CinematicsMod;
import com.ashalex.cinematics.api.Cinematics;
import com.ashalex.cinematics.client.gui.SettingsScreen;
import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLevelEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;

public final class CinematicsClient implements ClientModInitializer {

    private static KeyMapping settingsKey;
    private static boolean openSettings;

    @Override
    public void onInitializeClient() {
        Cinematics.setLocalPlayer(ClientCinematics::play);

        KeyMapping.Category category = KeyMapping.Category.register(CinematicsMod.id("cinematics"));
        SkipControl.register(category);
        settingsKey = KeyMappingHelper.registerKeyMapping(
                new KeyMapping("key.cinematics.settings", InputConstants.UNKNOWN.getValue(), category));

        ClientNetworking.register();
        ClientCommandRegistrationCallback.EVENT.register((dispatcher, context) -> ClientCommand.register(dispatcher));
        ClientLevelEvents.AFTER_CLIENT_LEVEL_CHANGE.register((client, level) -> ClientCinematics.clear());
        ClientTickEvents.END_CLIENT_TICK.register(CinematicsClient::tick);
    }

    private static void tick(Minecraft client) {
        if (settingsKey.consumeClick()) openSettings = true;
        if (!openSettings) return;
        openSettings = false;
        client.gui.setScreen(new SettingsScreen());
    }

    static void openSettingsNextTick() {
        openSettings = true;
    }
}
