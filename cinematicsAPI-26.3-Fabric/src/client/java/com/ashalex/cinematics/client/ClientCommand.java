package com.ashalex.cinematics.client;

import com.mojang.brigadier.CommandDispatcher;
import net.fabricmc.fabric.api.client.command.v2.ClientCommands;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;

final class ClientCommand {

    static void register(CommandDispatcher<FabricClientCommandSource> dispatcher) {
        dispatcher.register(ClientCommands.literal("cinematicsclient").then(ClientCommands.literal("settings").executes(context -> {
            CinematicsClient.openSettingsNextTick();
            return 1;
        })));
    }

    private ClientCommand() {}
}
