package com.ashalex.cinematics.client;

import com.ashalex.cinematics.camera.ActiveEffect;

import java.util.List;

final class FadingEffects {

    private static final float FADE_TICKS = 10f;

    private final List<ActiveEffect> effects;
    private float age;

    FadingEffects(List<ActiveEffect> effects) {
        this.effects = effects;
    }

    void advance(float ticks) {
        age += ticks;
    }

    boolean isOver() {
        return age >= FADE_TICKS;
    }

    void collect(List<ActiveEffect> into) {
        float amount = 1f - age / FADE_TICKS;
        for (ActiveEffect effect : effects) into.add(effect.fadedTo(amount, age));
    }
}
