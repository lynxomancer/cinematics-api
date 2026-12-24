package com.ashalex.cinematics.server;

import com.ashalex.cinematics.api.CinematicHandle;
import com.ashalex.cinematics.api.Sequence;
import com.ashalex.cinematics.camera.ActiveEffect;
import com.ashalex.cinematics.network.SkipPayload;
import com.ashalex.cinematics.timeline.Scene;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public final class ServerCinematics {

    private static final List<ServerSession> ACTIVE = new ArrayList<>();
    private static int nextId;

    public static void register() {
        ServerTickEvents.END_SERVER_TICK.register(server -> tick());
        ServerLifecycleEvents.SERVER_STOPPED.register(server -> {
            ACTIVE.clear();
            VanillaCameras.clear();
            VanillaDialogues.clear();
        });
        ServerPlayNetworking.registerGlobalReceiver(SkipPayload.TYPE, (payload, context) -> {
            for (ServerSession session : List.copyOf(ACTIVE)) {
                if (session.id() == payload.id()) session.requestSkip(context.player());
            }
        });
    }

    public static CinematicHandle play(Sequence sequence, Collection<ServerPlayer> players) {
        if (players.isEmpty()) throw new IllegalArgumentException("Tried to play a cinematic for nobody");
        ServerPlayer first = players.iterator().next();
        ServerLevel level = first.level();
        Vec3 origin = sequence.source().map(source -> new Scene(level, null, Vec3.ZERO).feet(source, 1f)).orElse(first.position());

        ServerSession session = new ServerSession(nextId++, sequence, level, origin, players);
        ACTIVE.add(session);
        session.updateAudience();
        session.begin(0f);
        return session;
    }

    private static void tick() {
        for (ServerSession session : List.copyOf(ACTIVE)) session.tick();
        ACTIVE.removeIf(session -> !session.isActive());

        Map<ServerPlayer, List<ActiveEffect>> vanilla = new HashMap<>();
        for (ServerSession session : ACTIVE) session.collectVanilla(vanilla);
        VanillaCameras.update(vanilla);
        VanillaDialogues.update(vanilla);
    }

    public static List<CinematicHandle> activeFor(ServerPlayer player) {
        return sessions().stream().filter(session -> session.isWatchedBy(player)).map(CinematicHandle.class::cast).toList();
    }

    static List<ServerSession> sessions() {
        return ACTIVE.stream().filter(ServerSession::isActive).toList();
    }

    private ServerCinematics() {}
}
