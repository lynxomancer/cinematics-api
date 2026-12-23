package com.ashalex.cinematics.effect;

import com.ashalex.cinematics.api.Target;
import com.ashalex.cinematics.camera.CameraPose;
import com.ashalex.cinematics.camera.EffectFrame;
import com.mojang.serialization.MapCodec;

public record FocusEffect(Target target) implements Effect {

    public static final MapCodec<FocusEffect> CODEC = Target.CODEC
            .optionalFieldOf("target", Target.source())
            .xmap(FocusEffect::new, FocusEffect::target);

    @Override
    public EffectType<?> type() {
        return EffectType.FOCUS;
    }

    @Override
    public void move(CameraPose pose, EffectFrame frame) {
        if (pose.settings().takeover()) pose.lookAt(frame.scene().eyes(target, frame.partialTick()), frame.weight());
    }

    @Override
    public boolean takesOver() {
        return true;
    }
}
