package com.ashalex.cinematics.camera;

import com.ashalex.cinematics.effect.Effect;

import java.util.Comparator;
import java.util.List;

public record ActiveEffect(Effect effect, EffectFrame frame) {

    private static final Comparator<ActiveEffect> TAKEOVERS_FIRST = Comparator.comparing(active -> !active.effect().takesOver());

    public static void applyAll(List<ActiveEffect> effects, CameraPose pose) {
        effects.stream().sorted(TAKEOVERS_FIRST).forEach(active -> active.effect().move(pose, active.frame()));
    }

    public ActiveEffect fadedTo(float amount, float extraTicks) {
        return new ActiveEffect(effect, new EffectFrame(frame.seconds() + extraTicks / 20f, frame.weight() * amount,
                frame.partialTick(), frame.seed(), frame.scene()));
    }
}
