package com.ashalex.cinematics.timeline;

import net.minecraft.util.Mth;

public final class SyncedClock {

    private static final float FAR_BEHIND = 40f;
    private static final float CLOSE_ENOUGH = 3f;
    private static final float CORRECTION_TICKS = 40f;
    private static final float SILENCE_TICKS = 100f;

    private float lastServerTime = Float.NaN;
    private float ticksSinceSync;
    private float speed = 1f;
    private float catchUp;

    public float pace(float ticks) {
        ticksSinceSync += ticks;
        if (ticksSinceSync > SILENCE_TICKS) speed = 1f;
        float paced = ticks * speed + catchUp;
        catchUp = 0f;
        return paced;
    }

    public void sync(float serverTime, float ownTime) {
        float behind = serverTime - ownTime;
        boolean first = Float.isNaN(lastServerTime) || ticksSinceSync <= 0f;
        float serverSpeed = first ? 1f : Mth.clamp((serverTime - lastServerTime) / ticksSinceSync, 0f, 1f);
        lastServerTime = serverTime;
        ticksSinceSync = 0f;

        if (behind > FAR_BEHIND) {
            catchUp = behind;
            speed = serverSpeed;
        } else if (serverSpeed > 0.9f && Math.abs(behind) < CLOSE_ENOUGH) {
            speed = 1f;
        } else {
            speed = Mth.clamp(serverSpeed + behind / CORRECTION_TICKS, 0f, 2f);
        }
    }

    public void restart() {
        lastServerTime = Float.NaN;
        ticksSinceSync = 0f;
        speed = 1f;
        catchUp = 0f;
    }
}
