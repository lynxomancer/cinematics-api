package com.ashalex.cinematics.client;

import com.ashalex.cinematics.CinematicsMod;
import com.ashalex.cinematics.api.CinematicHandle;
import com.ashalex.cinematics.api.Sequence;
import com.ashalex.cinematics.camera.ActiveEffect;
import com.ashalex.cinematics.camera.CameraPose;
import com.ashalex.cinematics.client.chat.ChatDialogue;
import com.ashalex.cinematics.effect.DialogueEffect;
import com.ashalex.cinematics.network.ControlPayload;
import com.ashalex.cinematics.network.PlayData;
import com.ashalex.cinematics.timeline.Scene;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

public final class ClientCinematics {

    private static final int MAX_FROM_SERVER = 64;

    private static final List<ClientSession> ACTIVE = new ArrayList<>();
    private static final List<FadingEffects> FADING = new ArrayList<>();
    private static float partialTick;

    static CinematicHandle play(Sequence sequence) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null) {
            throw new IllegalStateException("Cinematics can only play while in a world");
        }
        Vec3 origin = sequence.source().map(source -> new Scene(mc.level, null, Vec3.ZERO).feet(source, 1f)).orElse(mc.player.position());
        Scene scene = new Scene(mc.level, sequence.source().orElse(null), origin);
        ClientSession session = ClientSession.local(sequence, scene, System.nanoTime());
        ACTIVE.add(session);
        session.begin(0f);
        return session;
    }

    static void playFromServer(PlayData data) {
        if (ACTIVE.stream().filter(ClientSession::isFromServer).count() >= MAX_FROM_SERVER) {
            CinematicsMod.LOGGER.warn("Ignored a cinematic, the server already has {} running", MAX_FROM_SERVER);
            return;
        }
        Scene scene = new Scene(Minecraft.getInstance().level, data.source().orElse(null), data.origin());
        ClientSession session = ClientSession.fromServer(data, scene);
        ACTIVE.add(session);
        session.begin(data.time());
    }

    static void control(ControlPayload payload) {
        for (ClientSession session : List.copyOf(ACTIVE)) {
            if (session.serverId() != payload.id()) continue;
            switch (payload.action()) {
                case ControlPayload.STOP -> session.cancel();
                case ControlPayload.RELEASE -> session.release();
                case ControlPayload.SYNC -> session.syncWithServer(payload.value());
                default -> CinematicsMod.LOGGER.warn("Unknown cinematic action {}", payload.action());
            }
        }
    }

    public static void updateCamera(CameraPose pose, float partial) {
        float ticks = pose.passedTicks();
        partialTick = partial;
        LocalPlayer player = Minecraft.getInstance().player;
        if (player != null && !player.isAlive()) stopAll();

        List<ActiveEffect> effects = new ArrayList<>();
        for (ClientSession session : List.copyOf(ACTIVE)) {
            session.advanceSynced(ticks);
            if (session.isActive()) effects.addAll(session.activeEffects(partial));
        }
        ACTIVE.removeIf(session -> !session.isActive());
        List<DialogueEffect.Line> lines = DialogueEffect.lines(effects);
        DialogueBox.speak(lines);
        ChatDialogue.update(lines);

        for (FadingEffects fading : FADING) {
            fading.advance(ticks);
            if (!fading.isOver()) fading.collect(effects);
        }
        FADING.removeIf(FadingEffects::isOver);
        DialogueBox.show(effects);
        ActiveEffect.applyAll(effects, pose);
    }

    public static boolean isIdle() {
        return ACTIVE.isEmpty() && FADING.isEmpty();
    }

    static void fadeOut(ClientSession session) {
        List<ActiveEffect> effects = session.activeEffects(partialTick);
        if (!effects.isEmpty()) FADING.add(new FadingEffects(effects));
    }

    private static void stopAll() {
        List.copyOf(ACTIVE).forEach(ClientSession::cancel);
    }

    static void clear() {
        ACTIVE.clear();
        FADING.clear();
        DialogueBox.show(List.of());
        ChatDialogue.update(List.of());
    }

    public static List<CinematicHandle> active() {
        return List.copyOf(ACTIVE);
    }

    static @Nullable ClientSession skippable() {
        for (ClientSession session : ACTIVE.reversed()) {
            if (session.canSkip()) return session;
        }
        return null;
    }

    private ClientCinematics() {}
}
