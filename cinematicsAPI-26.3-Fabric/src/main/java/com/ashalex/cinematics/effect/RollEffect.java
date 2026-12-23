package com.ashalex.cinematics.effect;

import com.ashalex.cinematics.camera.CameraPose;
import com.ashalex.cinematics.camera.EffectFrame;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;

public record RollEffect(float degrees) implements Effect {

    public static final MapCodec<RollEffect> CODEC = Codec.floatRange(-3600f, 3600f)
            .fieldOf("degrees").xmap(RollEffect::new, RollEffect::degrees);

    @Override
    public EffectType<?> type() {
        return EffectType.ROLL;
    }

    @Override
    public void move(CameraPose pose, EffectFrame frame) {
        if (pose.settings().takeover()) pose.rotate(0f, 0f, degrees * frame.weight());
    }
}
