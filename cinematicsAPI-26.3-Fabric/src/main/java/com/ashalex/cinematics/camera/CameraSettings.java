package com.ashalex.cinematics.camera;

public record CameraSettings(float shake, float zoom, boolean takeover) {
    public static final CameraSettings DEFAULT = new CameraSettings(1f, 1f, true);
}
