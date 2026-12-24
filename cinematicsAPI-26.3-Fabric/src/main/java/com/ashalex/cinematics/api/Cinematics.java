package com.ashalex.cinematics.api;

import com.ashalex.cinematics.CinematicsMod;
import com.ashalex.cinematics.data.CinematicLibrary;
import com.ashalex.cinematics.effect.DialogueEffect;
import com.ashalex.cinematics.effect.Effect;
import com.ashalex.cinematics.effect.FocusEffect;
import com.ashalex.cinematics.effect.RollEffect;
import com.ashalex.cinematics.effect.SoftFocusEffect;
import com.ashalex.cinematics.effect.ZoomEffect;
import com.ashalex.cinematics.network.PlayPayload;
import com.ashalex.cinematics.server.ServerCinematics;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

import java.util.List;
import java.util.function.Function;

public final class Cinematics {

    private static Function<Sequence, CinematicHandle> localPlayer = sequence -> {
        throw new IllegalStateException("play() without players only works on the client. Use play(player) on a server");
    };

    public static ShakeBuilder shake(float strength) {
        return new ShakeBuilder(strength);
    }

    public static ShakeBuilder shake(float strength, float ticks) {
        return new ShakeBuilder(strength).easeOut(ticks);
    }

    public static SimpleEffectBuilder focus(Entity entity) {
        return focus(Target.of(entity));
    }

    public static SimpleEffectBuilder focus(Vec3 pos) {
        return focus(Target.of(pos));
    }

    public static SimpleEffectBuilder focus(Target target) {
        return effect(new FocusEffect(target));
    }

    public static SimpleEffectBuilder softFocus(Entity entity, float pull) {
        return softFocus(Target.of(entity), pull);
    }

    public static SimpleEffectBuilder softFocus(Vec3 pos, float pull) {
        return softFocus(Target.of(pos), pull);
    }

    public static SimpleEffectBuilder softFocus(Target target, float pull) {
        return effect(new SoftFocusEffect(target, pull));
    }

    public static OrbitBuilder orbit(Entity entity) {
        return orbit(Target.of(entity));
    }

    public static OrbitBuilder orbit(Vec3 pos) {
        return orbit(Target.of(pos));
    }

    public static OrbitBuilder orbit(Target target) {
        return new OrbitBuilder(target);
    }

    public static SimpleEffectBuilder zoom(float amount) {
        return effect(new ZoomEffect(amount));
    }

    public static SimpleEffectBuilder roll(float degrees) {
        return effect(new RollEffect(degrees));
    }

    public static DialogueBuilder dialogue(String text) {
        return dialogue(Component.literal(text));
    }

    public static DialogueBuilder dialogue(Component text) {
        return new DialogueBuilder(text, DialogueEffect.Place.SCREEN);
    }

    public static DialogueBuilder chat(String text) {
        return chat(Component.literal(text));
    }

    public static DialogueBuilder chat(Component text) {
        return new DialogueBuilder(text, DialogueEffect.Place.CHAT);
    }

    public static SimpleEffectBuilder effect(Effect effect) {
        return new SimpleEffectBuilder(effect);
    }

    public static Sequence sequence() {
        return new Sequence();
    }

    public static Sequence get(String id) {
        return get(Identifier.parse(id));
    }

    public static Sequence get(Identifier id) {
        return CinematicLibrary.INSTANCE.find(id).map(Sequence::of).orElseGet(() -> {
            CinematicsMod.LOGGER.error("There is no cinematic called {}, playing an empty one", id);
            return new Sequence();
        });
    }

    public static boolean hasMod(ServerPlayer player) {
        return ServerPlayNetworking.canSend(player, PlayPayload.TYPE);
    }

    public static List<CinematicHandle> activeFor(ServerPlayer player) {
        return ServerCinematics.activeFor(player);
    }

    public static void setLocalPlayer(Function<Sequence, CinematicHandle> player) {
        localPlayer = player;
    }

    static CinematicHandle playLocally(Sequence sequence) {
        return localPlayer.apply(sequence);
    }

    private Cinematics() {}
}
