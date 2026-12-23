package com.ashalex.cinematics.effect;

import com.ashalex.cinematics.api.Target;
import com.ashalex.cinematics.camera.CameraPose;
import com.ashalex.cinematics.camera.EffectFrame;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

import java.util.Optional;

public record OrbitEffect(Target target, float distance, float height, float speed,
                          Optional<Float> angle) implements Effect {

    public static final MapCodec<OrbitEffect> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            Target.CODEC.optionalFieldOf("target", Target.source()).forGetter(OrbitEffect::target),
            Codec.floatRange(0f, 128f).optionalFieldOf("distance", 6f).forGetter(OrbitEffect::distance),
            Codec.floatRange(-128f, 128f).optionalFieldOf("height", 1.5f).forGetter(OrbitEffect::height),
            Codec.floatRange(-3600f, 3600f).optionalFieldOf("speed", 30f).forGetter(OrbitEffect::speed),
            Codec.floatRange(-3600f, 3600f).optionalFieldOf("angle").forGetter(OrbitEffect::angle)
    ).apply(instance, OrbitEffect::new));

    @Override
    public EffectType<?> type() {
        return EffectType.ORBIT;
    }

    @Override
    public void move(CameraPose pose, EffectFrame frame) {
        if (!pose.settings().takeover()) return;
        Vec3 center = frame.scene().eyes(target, frame.partialTick());
        double start = angle.map(Float::doubleValue).orElseGet(() -> angleOf(pose.startPosition(), center));
        double now = (start + speed * frame.seconds()) * Mth.DEG_TO_RAD;
        Vec3 spot = center.add(-Math.sin(now) * distance, height, Math.cos(now) * distance);
        pose.travelTo(pose.stopAtWalls(center, spot), frame.weight());
        pose.lookAt(center, frame.weight());
    }

    private static double angleOf(Vec3 position, Vec3 center) {
        Vec3 away = position.subtract(center);
        return away.horizontalDistanceSqr() < 0.25 ? 0.0 : CameraPose.yawTowards(away);
    }

    @Override
    public boolean takesOver() {
        return true;
    }
}
