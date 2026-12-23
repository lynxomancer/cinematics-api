package com.ashalex.cinematics.effect;

import com.ashalex.cinematics.camera.CameraPose;
import com.ashalex.cinematics.camera.EffectFrame;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;

public record ZoomEffect(float amount) implements Effect {

    public static final MapCodec<ZoomEffect> CODEC = Codec.floatRange(0.1f, 20f)
            .fieldOf("amount").xmap(ZoomEffect::new, ZoomEffect::amount);

    @Override
    public EffectType<?> type() {
        return EffectType.ZOOM;
    }

    @Override
    public void move(CameraPose pose, EffectFrame frame) {
        pose.zoom((float) Math.pow(amount, frame.weight() * pose.settings().zoom()));
    }
}
