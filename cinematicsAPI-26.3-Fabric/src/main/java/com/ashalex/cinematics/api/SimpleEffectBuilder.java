package com.ashalex.cinematics.api;

import com.ashalex.cinematics.effect.Effect;

public final class SimpleEffectBuilder extends EffectBuilder<SimpleEffectBuilder> {

    private final Effect effect;

    SimpleEffectBuilder(Effect effect) {
        super(effect.type().defaults());
        this.effect = effect;
    }

    @Override
    protected SimpleEffectBuilder self() {
        return this;
    }

    @Override
    protected Effect effect() {
        return effect;
    }
}
