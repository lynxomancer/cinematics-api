package com.ashalex.cinematics.camera;

import com.ashalex.cinematics.timeline.Scene;

public record EffectFrame(float seconds, float weight, float partialTick, long seed, Scene scene) {}
