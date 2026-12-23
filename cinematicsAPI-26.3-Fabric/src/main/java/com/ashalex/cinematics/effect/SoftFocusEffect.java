package com.ashalex.cinematics.effect;

import com.ashalex.cinematics.api.Target;
import com.ashalex.cinematics.camera.CameraPose;
import com.ashalex.cinematics.camera.EffectFrame;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

public record SoftFocusEffect(Target target, float pull) implements Effect {

    private static final float PULL_PER_TICK = 0.12f;

    public static final MapCodec<SoftFocusEffect> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            Target.CODEC.optionalFieldOf("target", Target.source()).forGetter(SoftFocusEffect::target),
            Codec.floatRange(0f, 100f).optionalFieldOf("pull", 1f).forGetter(SoftFocusEffect::pull)
    ).apply(instance, SoftFocusEffect::new));

    @Override
    public EffectType<?> type() {
        return EffectType.SOFT_FOCUS;
    }

    @Override
    public void move(CameraPose pose, EffectFrame frame) {
        Player player = pose.player();
        if (player == null || !pose.settings().takeover()) return;
        Vec3 away = frame.scene().eyes(target, frame.partialTick()).subtract(player.getEyePosition(frame.partialTick()));
        if (away.lengthSqr() < 1.0e-4) return;
        float share = 1f - (float) Math.exp(-PULL_PER_TICK * pull * frame.weight() * pose.passedTicks());
        pose.turnPlayer(Mth.wrapDegrees(CameraPose.yawTowards(away) - player.getYRot()) * share,
                (CameraPose.pitchTowards(away) - player.getXRot()) * share);
    }
}
