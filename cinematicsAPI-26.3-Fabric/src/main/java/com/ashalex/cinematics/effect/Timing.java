package com.ashalex.cinematics.effect;

import com.ashalex.cinematics.api.Easing;

public record Timing(float easeIn, float hold, float easeOut, boolean stay, Easing easing) {

    public float length() {
        return stay ? easeIn : easeIn + hold + easeOut;
    }

    public float weightAt(float time, float releasedAt) {
        if (time < 0f) return 0f;

        if (stay) {
            if (time <= releasedAt) return rise(time);
            return releasedAt < 0f ? 0f : rise(releasedAt) * fall(time - releasedAt);
        }

        float easeOutStart = easeIn + hold;
        return time <= easeOutStart ? rise(time) : fall(time - easeOutStart);
    }

    private float rise(float time) {
        return time >= easeIn ? 1f : easing.apply(time / easeIn);
    }

    private float fall(float time) {
        return time >= easeOut ? 0f : easing.apply(1f - time / easeOut);
    }
}
