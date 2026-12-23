package com.ashalex.cinematics.api;

import com.ashalex.cinematics.effect.Effect;
import com.ashalex.cinematics.effect.EffectType;
import com.ashalex.cinematics.effect.ShakeEffect;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

import java.util.Optional;

public final class ShakeBuilder extends EffectBuilder<ShakeBuilder> {

    private final float strength;
    private float speed = 1f;
    private float roll = 0.3f;
    private float position;
    private Target from;
    private float range = 24f;
    private float falloff = 2f;

    ShakeBuilder(float strength) {
        super(EffectType.SHAKE.defaults());
        this.strength = strength;
    }

    public ShakeBuilder speed(float speed) {
        this.speed = speed;
        return this;
    }

    public ShakeBuilder roll(float roll) {
        this.roll = roll;
        return this;
    }

    public ShakeBuilder position(float position) {
        this.position = position;
        return this;
    }

    public ShakeBuilder from(Entity entity, float range) {
        return from(Target.of(entity), range);
    }

    public ShakeBuilder from(Vec3 pos, float range) {
        return from(Target.of(pos), range);
    }

    public ShakeBuilder from(Target target, float range) {
        this.from = target;
        this.range = range;
        return this;
    }

    public ShakeBuilder falloff(float power) {
        this.falloff = power;
        return this;
    }

    @Override
    protected ShakeBuilder self() {
        return this;
    }

    @Override
    protected Effect effect() {
        return new ShakeEffect(strength, speed, roll, position, Optional.ofNullable(from), range, falloff);
    }
}
