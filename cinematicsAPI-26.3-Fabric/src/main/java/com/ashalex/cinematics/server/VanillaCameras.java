package com.ashalex.cinematics.server;

import com.ashalex.cinematics.camera.ActiveEffect;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

final class VanillaCameras {

    private static final Map<ServerPlayer, VanillaCamera> CAMERAS = new HashMap<>();

    static void update(Map<ServerPlayer, List<ActiveEffect>> effects) {
        CAMERAS.values().removeIf(camera -> {
            if (camera.player.hasDisconnected() || camera.player.isRemoved()) return true;
            if (effects.containsKey(camera.player)) return false;
            camera.update(List.of());
            return !camera.hasTakenOver();
        });
        effects.forEach((player, active) -> CAMERAS.computeIfAbsent(player, VanillaCamera::new).update(active));
    }

    static boolean hasTakenOver(ServerPlayer player) {
        VanillaCamera camera = CAMERAS.get(player);
        return camera != null && camera.hasTakenOver();
    }

    static Vec3 viewpoint(ServerPlayer player) {
        VanillaCamera camera = CAMERAS.get(player);
        if (camera != null) {
            return camera.viewpoint();
        }
        return player.getEyePosition();
    }

    static void clear() {
        CAMERAS.clear();
    }

    private VanillaCameras() {}
}
