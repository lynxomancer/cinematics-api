package com.ashalex.cinematics.client.mixin;

import com.ashalex.cinematics.camera.CameraPose;
import com.ashalex.cinematics.client.ClientCinematics;
import com.ashalex.cinematics.client.ClientSettings;
import com.ashalex.cinematics.client.SkipControl;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.client.Camera;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Camera.class)
public abstract class CameraMixin {

    @Unique
    private static final double cinematics$TURN_SCALE = 0.15;

    @Shadow
    @Final
    private Quaternionf rotation;

    @Shadow
    @Final
    private Vector3f up;

    @Shadow
    @Final
    private Vector3f left;

    @Shadow
    private float xRot;

    @Shadow
    private float yRot;

    @Shadow
    private Vec3 position;

    @Shadow
    private boolean detached;

    @Unique
    private float cinematics$zoom = 1f;

    @Shadow
    protected abstract void setPosition(Vec3 position);

    @Shadow
    protected abstract void setRotation(float yRot, float xRot);

    @Shadow
    protected abstract void move(float forwards, float up, float right);

    @Shadow
    public abstract float getCameraEntityPartialTicks(DeltaTracker deltaTracker);

    @Shadow
    public abstract boolean isPanoramicMode();

    @Inject(method = "update", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/Camera;calculateFov(F)F"))
    private void cinematics$applyEffects(DeltaTracker deltaTracker, CallbackInfo ci) {
        cinematics$zoom = 1f;
        if (isPanoramicMode()) return;

        float ticks = Minecraft.getInstance().isPaused() ? 0f : deltaTracker.getGameTimeDeltaTicks();
        SkipControl.update(ticks);
        if (ClientCinematics.isIdle()) return;

        CameraPose pose = new CameraPose(Minecraft.getInstance().player, position, yRot, xRot, ticks, ClientSettings.get().forCamera());
        ClientCinematics.updateCamera(pose, getCameraEntityPartialTicks(deltaTracker));

        cinematics$turnPlayer(pose);
        cinematics$zoom = pose.zoom();
        if (pose.isAway()) detached = true;
        setPosition(pose.position());
        setRotation(pose.yaw(), pose.pitch());
        if (pose.roll() != 0f) {
            rotation.rotateZ(pose.roll() * Mth.DEG_TO_RAD);
            up.set(0f, 1f, 0f).rotate(rotation);
            left.set(-1f, 0f, 0f).rotate(rotation);
        }
        move(pose.forward(), pose.up(), pose.right());
    }

    @Unique
    private static void cinematics$turnPlayer(CameraPose pose) {
        if (pose.player() == null || pose.playerYaw() == 0f && pose.playerPitch() == 0f) return;
        pose.player().turn(pose.playerYaw() / cinematics$TURN_SCALE, pose.playerPitch() / cinematics$TURN_SCALE);
    }

    @ModifyExpressionValue(method = "update", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/Camera;calculateFov(F)F"))
    private float cinematics$zoomFov(float fov) {
        return cinematics$zoom == 1f ? fov : Mth.clamp(fov / cinematics$zoom, 1f, 150f);
    }
}
