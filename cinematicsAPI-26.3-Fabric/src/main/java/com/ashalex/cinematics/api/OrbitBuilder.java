package com.ashalex.cinematics.api;

import com.ashalex.cinematics.effect.Effect;
import com.ashalex.cinematics.effect.EffectType;
import com.ashalex.cinematics.effect.OrbitEffect;

import java.util.Optional;

public final class OrbitBuilder extends EffectBuilder<OrbitBuilder> {

    private final Target target;
    private float distance = 6f;
    private float height = 1.5f;
    private float speed = 30f;
    private Float angle;

    OrbitBuilder(Target target) {
        super(EffectType.ORBIT.defaults());
        this.target = target;
    }

    public OrbitBuilder distance(float blocks) {
        this.distance = blocks;
        return this;
    }

    public OrbitBuilder height(float blocks) {
        this.height = blocks;
        return this;
    }

    public OrbitBuilder speed(float degreesPerSecond) {
        this.speed = degreesPerSecond;
        return this;
    }

    public OrbitBuilder startAngle(float degrees) {
        this.angle = degrees;
        return this;
    }

    @Override
    protected OrbitBuilder self() {
        return this;
    }

    @Override
    protected Effect effect() {
        return new OrbitEffect(target, distance, height, speed, Optional.ofNullable(angle));
    }
}
