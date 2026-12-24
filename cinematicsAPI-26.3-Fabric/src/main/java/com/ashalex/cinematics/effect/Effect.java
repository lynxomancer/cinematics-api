package com.ashalex.cinematics.effect;

import com.ashalex.cinematics.camera.CameraPose;
import com.ashalex.cinematics.camera.EffectFrame;

public interface Effect {
    EffectType<?> type();

    void move(CameraPose pose, EffectFrame frame);

    default Timing defaults() {
        return type().defaults();
    }

    default boolean takesOver() {
        return false;
    }
}
