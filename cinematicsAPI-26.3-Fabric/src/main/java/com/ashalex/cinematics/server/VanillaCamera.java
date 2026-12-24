package com.ashalex.cinematics.server;

import com.ashalex.cinematics.camera.ActiveEffect;
import com.ashalex.cinematics.camera.CameraPose;
import com.ashalex.cinematics.camera.CameraSettings;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundAddEntityPacket;
import net.minecraft.network.protocol.game.ClientboundEntityPositionSyncPacket;
import net.minecraft.network.protocol.game.ClientboundPlayerAbilitiesPacket;
import net.minecraft.network.protocol.game.ClientboundPlayerRotationPacket;
import net.minecraft.network.protocol.game.ClientboundRemoveEntitiesPacket;
import net.minecraft.network.protocol.game.ClientboundSetCameraPacket;
import net.minecraft.network.protocol.game.ClientboundSetEntityDataPacket;
import net.minecraft.network.protocol.game.ClientboundSetPassengersPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Display;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.Interaction;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Abilities;
import net.minecraft.world.phys.Vec3;

import java.util.List;

final class VanillaCamera {

    private static final int SMOOTHING_TICKS = 2;
    private static final int TICKS_TO_HAND_BACK = 8;
    private static final float EYES_PER_HEIGHT = 0.85f;
    private static final double NUDGE = 0.0001;

    final ServerPlayer player;
    private Display.ItemDisplay camera;
    private Interaction head;
    private float headEyeHeight;
    private float eyeHeight;
    private int handBackTicks;
    private double nudge;
    private float shakeYaw;
    private float shakePitch;
    private float fov = 1f;

    VanillaCamera(ServerPlayer player) {
        this.player = player;
    }

    boolean hasTakenOver() {
        return camera != null;
    }

    Vec3 viewpoint() {
        return camera != null ? camera.position() : player.getEyePosition();
    }

    void update(List<ActiveEffect> effects) {
        float yaw = player.getYRot();
        float pitch = player.getXRot();
        CameraPose pose = new CameraPose(player, player.getEyePosition(), yaw, pitch, 1f, CameraSettings.DEFAULT);
        ActiveEffect.applyAll(effects, pose);

        boolean canTakeOver = player.getCamera() == player && player.isAlive();
        if (canTakeOver && effects.stream().anyMatch(active -> active.effect().takesOver())) {
            turnHead(pose, 0f, 0f);
            setFov(1f);
            fly(zoomedPosition(pose), pose.yaw(), pose.pitch());
        } else {
            if (canTakeOver) handBack();
            else drop();
            turnHead(pose, pose.yaw() - yaw, pose.pitch() - pitch);
            setFov(1f / pose.zoom());
        }
    }

    private void turnHead(CameraPose pose, float yaw, float pitch) {
        float turnYaw = yaw - shakeYaw + pose.playerYaw();
        float turnPitch = pitch - shakePitch + pose.playerPitch();
        shakeYaw = yaw;
        shakePitch = pitch;
        if (turnYaw != 0f || turnPitch != 0f) turn(turnYaw, turnPitch);
    }

    private void turn(float yaw, float pitch) {
        send(new ClientboundPlayerRotationPacket(yaw, true, pitch, true));
    }

    private static Vec3 zoomedPosition(CameraPose pose) {
        Vec3 target = pose.lookingAt();
        if (target == null || pose.zoom() == 1f) return pose.position();
        Vec3 closer = target.lerp(pose.position(), 1f / pose.zoom());
        return pose.stopAtWalls(pose.position(), closer);
    }

    private void fly(Vec3 position, float yaw, float pitch) {
        if (camera == null) eyeHeight = player.getEyeHeight();
        if (camera == null || head != null) {
            removeEntities();
            spawnCamera();
            send(new ClientboundSetCameraPacket(camera));
        }
        moveCamera(position, yaw, pitch);
        eyeHeight *= 0.5f;
    }

    private void handBack() {
        if (camera == null) return;
        if (head == null) {
            removeEntities();
            spawnCamera();
            spawnHead();
            send(new ClientboundSetCameraPacket(head));
            handBackTicks = 0;
        }
        moveCamera(player.getEyePosition().subtract(0, headEyeHeight, 0), player.getYRot(), player.getXRot());
        eyeHeight += (headEyeHeight - eyeHeight) * 0.5f;
        if (++handBackTicks > TICKS_TO_HAND_BACK) drop();
    }

    private void drop() {
        if (camera == null) return;
        send(new ClientboundPlayerRotationPacket(player.getYRot(), false, player.getXRot(), false));
        send(new ClientboundSetCameraPacket(player.getCamera()));
        removeEntities();
    }

    private void spawnCamera() {
        camera = new Display.ItemDisplay(EntityTypes.ITEM_DISPLAY, player.level());
        spawn(camera, player.getEyePosition().subtract(0, eyeHeight, 0));
        camera.setPosRotInterpolationDuration(SMOOTHING_TICKS);
        sendData(camera);
    }

    private void spawnHead() {
        headEyeHeight = player.getEyeHeight();
        head = new Interaction(EntityTypes.INTERACTION, player.level());
        head.setWidth(0f);
        head.setHeight(headEyeHeight / EYES_PER_HEIGHT);
        spawn(head, camera.position());
        sendData(head);
        head.startRiding(camera, true, false);
        send(new ClientboundSetPassengersPacket(camera));
    }

    private void spawn(Entity entity, Vec3 position) {
        entity.snapTo(position, player.getYRot(), player.getXRot());
        send(new ClientboundAddEntityPacket(entity.getId(), entity.getUUID(), position.x, position.y, position.z,
                entity.getXRot(), entity.getYRot(), entity.getType(), 0, Vec3.ZERO, entity.getYRot()));
        send(ClientboundEntityPositionSyncPacket.of(entity));
    }

    private void sendData(Entity entity) {
        send(new ClientboundSetEntityDataPacket(entity.getId(), entity.getEntityData().getNonDefaultValues()));
    }

    private void moveCamera(Vec3 position, float yaw, float pitch) {
        nudge = NUDGE - nudge;
        camera.snapTo(position.add(0, nudge, 0), yaw, pitch);
        send(ClientboundEntityPositionSyncPacket.of(camera));
    }

    private void removeEntities() {
        if (head != null) send(new ClientboundRemoveEntitiesPacket(head.getId()));
        if (camera != null) send(new ClientboundRemoveEntitiesPacket(camera.getId()));
        head = null;
        camera = null;
    }

    private void setFov(float wanted) {
        if (wanted == 1f && fov == 1f) return;
        fov = wanted;
        Abilities shown = new Abilities();
        shown.apply(player.getAbilities().pack());
        if (wanted != 1f) shown.setWalkingSpeed(walkingSpeedFor(wanted));
        send(new ClientboundPlayerAbilitiesPacket(shown));
    }

    private float walkingSpeedFor(float wantedFov) {
        float speed = (float) player.getAttributeValue(Attributes.MOVEMENT_SPEED);
        float normalFov = (speed / player.getAbilities().getWalkingSpeed() + 1f) / 2f;
        float ratio = Mth.clamp(normalFov * wantedFov, 0.1f, 1.5f) * 2f - 1f;
        if (Math.abs(ratio) < 0.01f) ratio = 0.01f;
        return speed / ratio;
    }

    private void send(Packet<? super ClientGamePacketListener> packet) {
        player.connection.send(packet);
    }
}
