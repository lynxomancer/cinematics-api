package com.ashalex.cinematics.effect;

import com.ashalex.cinematics.api.Target;
import com.ashalex.cinematics.camera.CameraPose;
import com.ashalex.cinematics.camera.EffectFrame;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.util.Mth;

import java.util.Optional;
import java.util.Random;

public record ShakeEffect(float strength, float speed, float roll, float position,
                          Optional<Target> from, float range, float falloff) implements Effect {

    private static final float POSITION_SCALE = 0.06f;

    public static final MapCodec<ShakeEffect> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            Codec.floatRange(0f, 100f).fieldOf("strength").forGetter(ShakeEffect::strength),
            Codec.floatRange(0f, 100f).optionalFieldOf("speed", 1f).forGetter(ShakeEffect::speed),
            Codec.floatRange(-100f, 100f).optionalFieldOf("roll", 0.3f).forGetter(ShakeEffect::roll),
            Codec.floatRange(0f, 100f).optionalFieldOf("position", 0f).forGetter(ShakeEffect::position),
            Target.CODEC.optionalFieldOf("from").forGetter(ShakeEffect::from),
            Codec.floatRange(0f, 100_000f).optionalFieldOf("range", 24f).forGetter(ShakeEffect::range),
            Codec.floatRange(0f, 100f).optionalFieldOf("falloff", 2f).forGetter(ShakeEffect::falloff)
    ).apply(instance, ShakeEffect::new));

    @Override
    public EffectType<?> type() {
        return EffectType.SHAKE;
    }

    public float strengthAt(double distance) {
        if (distance >= range) return 0f;
        return (float) Math.pow(1.0 - distance / range, falloff);
    }

    @Override
    public void move(CameraPose pose, EffectFrame frame) {
        float power = strength * frame.weight() * pose.settings().shake();
        if (from.isPresent()) {
            power *= strengthAt(pose.position().distanceTo(frame.scene().feet(from.get(), frame.partialTick())));
        }
        if (power <= 0f) return;

        Random phases = new Random(frame.seed());
        float time = frame.seconds() * speed;
        float yaw = wave(time, 32f, phases) + 0.5f * wave(time, 18f, phases);
        float pitch = wave(time, 36f, phases) + 0.5f * wave(time, 15.7f, phases);
        pose.rotate(yaw * power, pitch * power, wave(time, 27f, phases) * roll * power);

        float distance = power * position * POSITION_SCALE;
        pose.nudge(wave(time, 29f, phases) * distance, wave(time, 34f, phases) * distance, wave(time, 21f, phases) * distance);
    }

    private static float wave(float time, float speed, Random phases) {
        return Mth.sin(time * speed + phases.nextFloat() * Mth.TWO_PI);
    }
}
