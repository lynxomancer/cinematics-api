package com.ashalex.cinematics.server;

import com.ashalex.cinematics.api.Sequence;
import com.ashalex.cinematics.camera.ActiveEffect;
import com.ashalex.cinematics.network.ControlPayload;
import com.ashalex.cinematics.network.PlayData;
import com.ashalex.cinematics.network.PlayPayload;
import com.ashalex.cinematics.timeline.Scene;
import com.ashalex.cinematics.timeline.Session;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Optional;

final class ServerSession extends Session {

    private static final int TICKS_TO_WAIT_FOR_MOD = 40;
    private static final int TICKS_BETWEEN_SYNCS = 20;
    private static final int SNEAK_TICKS_TO_SKIP = 20;
    private static final int TICKS_BETWEEN_HINTS = 40;

    private final int id;
    private final ServerLevel level;
    private final Scene scene;
    private final long seed;
    private final int startTick;
    private final List<ServerPlayer> waiting;
    private final List<Viewer> viewers = new ArrayList<>();

    ServerSession(int id, Sequence sequence, ServerLevel level, Vec3 origin, Collection<ServerPlayer> players) {
        super(sequence);
        this.id = id;
        this.level = level;
        this.scene = new Scene(level, sequence.source().orElse(null), origin);
        this.seed = level.getRandom().nextLong();
        this.startTick = level.getServer().getTickCount();
        this.waiting = new ArrayList<>(players);
    }

    int id() {
        return id;
    }

    boolean isWatchedBy(ServerPlayer player) {
        return viewers.stream().anyMatch(viewer -> viewer.player == player && !viewer.skipped);
    }

    void tick() {
        updateAudience();
        int age = level.getServer().getTickCount() - startTick;
        if (!isActive() || age == 0) return;
        advance(1f);
        if (!isActive()) return;
        if (age % TICKS_BETWEEN_SYNCS == 0) sendAll(ControlPayload.SYNC, elapsed());
        if (timeline().skippable()) watchForSneaking(age);
    }

    void updateAudience() {
        viewers.removeIf(Viewer::isGone);
        waiting.removeIf(player -> player.hasDisconnected() || !player.isAlive() || join(player));
        if (viewers.isEmpty() && waiting.isEmpty()) release();
        else skipIfEveryoneDid();
    }

    private boolean join(ServerPlayer player) {
        boolean hasMod = ServerPlayNetworking.canSend(player, PlayPayload.TYPE);
        if (!hasMod && player.tickCount < TICKS_TO_WAIT_FOR_MOD) return false;
        viewers.add(new Viewer(player, hasMod));
        if (hasMod) {
            Optional<Float> released = Float.isInfinite(releasedAt()) ? Optional.empty() : Optional.of(releasedAt());
            PlayData data = new PlayData(id, elapsed(), released, seed, Optional.ofNullable(scene.source()), scene.origin(), timeline());
            ServerPlayNetworking.send(player, PlayPayload.of(data, level.registryAccess()));
        }
        return true;
    }

    void collectVanilla(Map<ServerPlayer, List<ActiveEffect>> effects) {
        if (!isActive() || timeline().modOnly()) return;
        List<ActiveEffect> active = timeline().activeAt(elapsed(), releasedAt(), scene, seed, 1f);
        if (active.isEmpty()) return;
        for (Viewer viewer : viewers) {
            if (viewer.hasMod || viewer.skipped) continue;
            effects.computeIfAbsent(viewer.player, player -> new ArrayList<>()).addAll(active);
        }
    }

    private void watchForSneaking(int age) {
        for (Viewer viewer : List.copyOf(viewers)) {
            if (viewer.hasMod || viewer.skipped) continue;
            if (!VanillaDialogues.isTalkingTo(viewer.player) && !VanillaCameras.hasTakenOver(viewer.player)) continue;
            if (age % TICKS_BETWEEN_HINTS == 2) showHint(viewer);
            viewer.sneakTicks = viewer.player.getLastClientInput().shift() ? viewer.sneakTicks + 1 : 0;
            if (viewer.sneakTicks >= SNEAK_TICKS_TO_SKIP) requestSkip(viewer.player);
        }
    }

    private void showHint(Viewer viewer) {
        Component hint = Component.literal("Hold ").append(Component.keybind("key.sneak")).append(" to skip");
        if (!VanillaDialogues.isUsingActionBar(viewer.player)) viewer.player.sendOverlayMessage(hint);
        else if (!viewer.hinted) viewer.player.sendSystemMessage(hint);
        viewer.hinted = true;
    }

    void requestSkip(ServerPlayer player) {
        if (!isActive() || !timeline().skippable()) return;
        for (Viewer viewer : viewers) {
            if (viewer.player != player || viewer.skipped) continue;
            viewer.skipped = true;
            send(viewer, ControlPayload.STOP, 0f);
        }
        skipIfEveryoneDid();
    }

    private void skipIfEveryoneDid() {
        if (waiting.isEmpty() && !viewers.isEmpty() && viewers.stream().allMatch(viewer -> viewer.skipped)) finishNow();
    }

    @Override
    public void skip() {
        if (!isActive()) return;
        sendAll(ControlPayload.STOP, 0f);
        finishNow();
    }

    @Override
    public void release() {
        if (!isActive()) return;
        super.release();
        sendAll(ControlPayload.RELEASE, 0f);
    }

    @Override
    protected void beforeCancel() {
        sendAll(ControlPayload.STOP, 0f);
    }

    private void sendAll(String action, float value) {
        for (Viewer viewer : viewers) {
            if (!viewer.skipped) send(viewer, action, value);
        }
    }

    private void send(Viewer viewer, String action, float value) {
        if (!viewer.hasMod || !ServerPlayNetworking.canSend(viewer.player, ControlPayload.TYPE)) return;
        ServerPlayNetworking.send(viewer.player, new ControlPayload(id, action, value));
    }
}
