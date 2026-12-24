package com.ashalex.cinematics.timeline;

import com.ashalex.cinematics.api.Easing;
import com.ashalex.cinematics.data.Codecs;
import com.ashalex.cinematics.effect.DialogueEffect;
import com.ashalex.cinematics.effect.Effect;
import com.ashalex.cinematics.effect.EffectType;
import com.ashalex.cinematics.effect.Timing;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.nbt.NbtOps;

import java.util.Optional;

public record Clip(Effect effect, Timing timing, float start) {

    private static final MapCodec<Effect> EFFECT_CODEC = EffectType.CODEC.dispatchMap("effect", Effect::type, EffectType::codec);

    public static final MapCodec<Clip> MAP_CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            EFFECT_CODEC.forGetter(Clip::effect),
            Codecs.TICKS.optionalFieldOf("ease_in").forGetter(clip -> Optional.of(clip.timing.easeIn())),
            Codecs.TICKS.optionalFieldOf("hold").forGetter(clip -> Optional.of(clip.timing.hold())),
            Codecs.TICKS.optionalFieldOf("ease_out").forGetter(clip -> Optional.of(clip.timing.easeOut())),
            Codec.BOOL.optionalFieldOf("stay").forGetter(clip -> Optional.of(clip.timing.stay())),
            Easing.CODEC.optionalFieldOf("easing").forGetter(clip -> Optional.of(clip.timing.easing()))
    ).apply(instance, Clip::read));

    private static Clip read(Effect effect, Optional<Float> easeIn, Optional<Float> hold, Optional<Float> easeOut,
                             Optional<Boolean> stay, Optional<Easing> easing) {
        Timing defaults = effect.defaults();
        return new Clip(effect, new Timing(easeIn.orElse(defaults.easeIn()), hold.orElse(defaults.hold()),
                easeOut.orElse(defaults.easeOut()), stay.orElse(defaults.stay()), easing.orElse(defaults.easing())), 0f);
    }

    public Clip validated() {
        Effect checked = effect instanceof DialogueEffect dialogue ? dialogue.withoutWords() : effect;
        MAP_CODEC.codec().encodeStart(NbtOps.INSTANCE, new Clip(checked, timing, start)).error().ifPresent(error -> {
            throw new IllegalArgumentException("Bad value in " + effect.getClass().getSimpleName() + ": " + error.message());
        });
        return this;
    }

    public Clip startingAt(float tick) {
        return new Clip(effect, timing, tick);
    }

    public float end() {
        return start + timing.length();
    }

    public float weightAt(float time, float releasedAt) {
        return timing.weightAt(time - start, releasedAt - start);
    }
}
