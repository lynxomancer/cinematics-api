package com.ashalex.cinematics.client;

import com.ashalex.cinematics.api.Sequence;
import com.ashalex.cinematics.camera.ActiveEffect;
import com.ashalex.cinematics.network.PlayData;
import com.ashalex.cinematics.network.SkipPayload;
import com.ashalex.cinematics.timeline.Scene;
import com.ashalex.cinematics.timeline.Session;
import com.ashalex.cinematics.timeline.SyncedClock;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;

import java.util.List;

final class ClientSession extends Session {

    private static final int LOCAL = -1;

    private final int serverId;
    private final Scene scene;
    private final long seed;
    private final SyncedClock clock = new SyncedClock();

    private ClientSession(Sequence sequence, int serverId, Scene scene, long seed) {
        super(sequence);
        this.serverId = serverId;
        this.scene = scene;
        this.seed = seed;
    }

    static ClientSession local(Sequence sequence, Scene scene, long seed) {
        return new ClientSession(sequence, LOCAL, scene, seed);
    }

    static ClientSession fromServer(PlayData data, Scene scene) {
        ClientSession session = new ClientSession(Sequence.of(data.timeline()), data.id(), scene, data.seed());
        data.releasedAt().ifPresent(session::wasReleasedAt);
        return session;
    }

    int serverId() {
        return serverId;
    }

    boolean isFromServer() {
        return serverId != LOCAL;
    }

    boolean canSkip() {
        return isActive() && timeline().skippable() && (!isFromServer() || ClientPlayNetworking.canSend(SkipPayload.TYPE));
    }

    void advanceSynced(float ticks) {
        advance(clock.pace(ticks));
    }

    void syncWithServer(float serverTime) {
        if (Float.isFinite(serverTime)) clock.sync(serverTime, elapsed());
    }

    List<ActiveEffect> activeEffects(float partialTick) {
        return timeline().activeAt(elapsed(), releasedAt(), scene, seed, partialTick);
    }

    @Override
    public void skip() {
        if (!canSkip()) return;
        if (isFromServer()) {
            ClientPlayNetworking.send(new SkipPayload(serverId));
        } else {
            ClientCinematics.fadeOut(this);
            finishNow();
        }
    }

    @Override
    protected void beforeCancel() {
        ClientCinematics.fadeOut(this);
    }
}
