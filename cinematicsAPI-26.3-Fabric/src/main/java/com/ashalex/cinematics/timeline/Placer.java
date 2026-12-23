package com.ashalex.cinematics.timeline;

public final class Placer {

    private float groupStart;
    private float groupEnd;

    public float next(float delay, float length) {
        groupStart = groupEnd + delay;
        groupEnd = groupStart + length;
        return groupStart;
    }

    public float with(float delay, float length) {
        float start = groupStart + delay;
        groupEnd = Math.max(groupEnd, start + length);
        return start;
    }

    public float at(float tick, float length) {
        groupStart = tick;
        groupEnd = Math.max(groupEnd, tick + length);
        return tick;
    }

    public float end() {
        return groupEnd;
    }
}
