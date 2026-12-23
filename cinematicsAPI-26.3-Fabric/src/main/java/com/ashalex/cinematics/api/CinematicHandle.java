package com.ashalex.cinematics.api;

public interface CinematicHandle {
    boolean isActive();

    float elapsed();

    float length();

    void cancel();

    void release();

    void skip();

    CinematicHandle onFinish(Runnable action);
}
