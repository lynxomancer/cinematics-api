package com.ashalex.cinematics.camera;

import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

public final class CameraPose {

    private static final double AWAY_DISTANCE = 0.6;
    private static final double WALL_GAP = 0.3;
    private static final float MAX_NUDGE = 0.15f;

    private final @Nullable Player player;
    private final CameraSettings settings;
    private final float passedTicks;
    private final Vec3 startPosition;

    private Vec3 position;
    private Vec3 lookingAt;
    private float yaw;
    private float pitch;
    private float roll;
    private float zoom = 1f;
    private float right;
    private float up;
    private float forward;
    private float playerYaw;
    private float playerPitch;

    public CameraPose(@Nullable Player player, Vec3 position, float yaw, float pitch, float passedTicks, CameraSettings settings) {
        this.player = player;
        this.startPosition = position;
        this.position = position;
        this.yaw = yaw;
        this.pitch = pitch;
        this.passedTicks = passedTicks;
        this.settings = settings;
    }

    public void lookAt(Vec3 target, float weight) {
        lookingAt = target;
        Vec3 away = target.subtract(position);
        if (away.lengthSqr() < 1.0e-4) return;
        yaw += Mth.wrapDegrees(yawTowards(away) - yaw) * weight;
        pitch += (pitchTowards(away) - pitch) * weight;
    }

    public void travelTo(Vec3 target, float weight) {
        position = position.lerp(target, weight);
    }

    public void rotate(float yaw, float pitch, float roll) {
        this.yaw += yaw;
        this.pitch += pitch;
        this.roll += roll;
    }

    public void nudge(float right, float up, float forward) {
        this.right += right;
        this.up += up;
        this.forward += forward;
    }

    public void zoom(float amount) {
        zoom *= amount;
    }

    public void turnPlayer(float yaw, float pitch) {
        playerYaw += yaw;
        playerPitch += pitch;
    }

    public Vec3 stopAtWalls(Vec3 from, Vec3 to) {
        if (player == null) return to;
        HitResult hit = player.level().clip(new ClipContext(from, to, ClipContext.Block.VISUAL, ClipContext.Fluid.NONE, player));
        if (hit.getType() == HitResult.Type.MISS) return to;
        double reach = Math.max(0.0, hit.getLocation().distanceTo(from) - WALL_GAP);
        return from.add(to.subtract(from).normalize().scale(reach));
    }

    public static float yawTowards(Vec3 away) {
        return (float) (Mth.atan2(away.z, away.x) * Mth.RAD_TO_DEG) - 90f;
    }

    public static float pitchTowards(Vec3 away) {
        return (float) -(Mth.atan2(away.y, away.horizontalDistance()) * Mth.RAD_TO_DEG);
    }

    public @Nullable Player player() {
        return player;
    }

    public CameraSettings settings() {
        return settings;
    }

    public float passedTicks() {
        return passedTicks;
    }

    public Vec3 startPosition() {
        return startPosition;
    }

    public Vec3 position() {
        return position;
    }

    public @Nullable Vec3 lookingAt() {
        return lookingAt;
    }

    public boolean isAway() {
        return position.distanceTo(startPosition) > AWAY_DISTANCE;
    }

    public float yaw() {
        return yaw;
    }

    public float pitch() {
        return Mth.clamp(pitch, -90f, 90f);
    }

    public float roll() {
        return roll;
    }

    public float zoom() {
        return zoom;
    }

    public float right() {
        return Mth.clamp(right, -MAX_NUDGE, MAX_NUDGE);
    }

    public float up() {
        return Mth.clamp(up, -MAX_NUDGE, MAX_NUDGE);
    }

    public float forward() {
        return Mth.clamp(forward, -MAX_NUDGE, MAX_NUDGE);
    }

    public float playerYaw() {
        return playerYaw;
    }

    public float playerPitch() {
        return playerPitch;
    }
}
