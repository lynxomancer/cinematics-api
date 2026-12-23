package com.ashalex.cinematics.client;

import com.ashalex.cinematics.network.ControlPayload;
import com.ashalex.cinematics.network.PlayPayload;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;

final class ClientNetworking {

    static void register() {
        ClientPlayNetworking.registerGlobalReceiver(PlayPayload.TYPE, (payload, context) ->
                payload.read(context.player().registryAccess()).ifPresent(ClientCinematics::playFromServer));
        ClientPlayNetworking.registerGlobalReceiver(ControlPayload.TYPE, (payload, context) ->
                ClientCinematics.control(payload));
        ClientPlayConnectionEvents.DISCONNECT.register((listener, client) -> client.execute(ClientCinematics::clear));
    }

    private ClientNetworking() {}
}
