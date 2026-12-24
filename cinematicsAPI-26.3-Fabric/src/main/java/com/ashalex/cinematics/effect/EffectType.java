package com.ashalex.cinematics.effect;

import com.ashalex.cinematics.CinematicsMod;
import com.ashalex.cinematics.api.Easing;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.MapCodec;
import net.minecraft.resources.Identifier;

import java.util.LinkedHashMap;
import java.util.Map;

public record EffectType<E extends Effect>(Identifier id, MapCodec<E> codec, Timing defaults) {

    private static final Map<Identifier, EffectType<?>> TYPES = new LinkedHashMap<>();

    public static final Codec<EffectType<?>> CODEC = Codec.STRING.comapFlatMap(EffectType::find, type -> type.id().toString());

    public static final EffectType<ShakeEffect> SHAKE =
            register(CinematicsMod.id("shake"), ShakeEffect.CODEC, new Timing(0f, 0f, 20f, false, Easing.SMOOTH));
    public static final EffectType<FocusEffect> FOCUS =
            register(CinematicsMod.id("focus"), FocusEffect.CODEC, new Timing(15f, 40f, 15f, false, Easing.SMOOTH));
    public static final EffectType<SoftFocusEffect> SOFT_FOCUS =
            register(CinematicsMod.id("soft_focus"), SoftFocusEffect.CODEC, new Timing(15f, 40f, 15f, false, Easing.SMOOTH));
    public static final EffectType<OrbitEffect> ORBIT =
            register(CinematicsMod.id("orbit"), OrbitEffect.CODEC, new Timing(20f, 80f, 20f, false, Easing.SMOOTH));
    public static final EffectType<ZoomEffect> ZOOM =
            register(CinematicsMod.id("zoom"), ZoomEffect.CODEC, new Timing(10f, 20f, 10f, false, Easing.SMOOTH));
    public static final EffectType<RollEffect> ROLL =
            register(CinematicsMod.id("roll"), RollEffect.CODEC, new Timing(10f, 20f, 10f, false, Easing.SMOOTH));

    public static final EffectType<DialogueEffect> DIALOGUE =
            register(CinematicsMod.id("dialogue"), DialogueEffect.CODEC, new Timing(5f, 40f, 10f, false, Easing.SMOOTH));

    public static <E extends Effect> EffectType<E> register(Identifier id, MapCodec<E> codec, Timing defaults) {
        EffectType<E> type = new EffectType<>(id, codec, defaults);
        if (TYPES.putIfAbsent(id, type) != null) {
            throw new IllegalStateException("Effect " + id + " is already registered");
        }
        return type;
    }

    private static DataResult<EffectType<?>> find(String name) {
        Identifier id = name.contains(":") ? Identifier.tryParse(name) : CinematicsMod.id(name);
        EffectType<?> type = TYPES.get(id);
        if (type != null) return DataResult.success(type);
        return DataResult.error(() -> "Unknown effect '" + name + "'. Known effects: " + TYPES.keySet());
    }
}
