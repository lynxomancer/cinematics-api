package com.ashalex.cinematics.api;

import com.mojang.serialization.Codec;
import net.minecraft.util.StringRepresentable;

public enum Easing implements StringRepresentable {
    LINEAR("linear") {
        @Override
        public float apply(float x) {
            return x;
        }
    },
    SMOOTH("smooth") {
        @Override
        public float apply(float x) {
            return x * x * (3f - 2f * x);
        }
    },
    SLOW_START("slow_start") {
        @Override
        public float apply(float x) {
            return x * x * x;
        }
    },
    FAST_START("fast_start") {
        @Override
        public float apply(float x) {
            float left = 1f - x;
            return 1f - left * left * left;
        }
    };

    public static final Codec<Easing> CODEC = StringRepresentable.fromEnum(Easing::values);

    private final String name;

    Easing(String name) {
        this.name = name;
    }

    public abstract float apply(float x);

    @Override
    public String getSerializedName() {
        return name;
    }
}
