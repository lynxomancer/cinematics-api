package com.ashalex.cinematics.network;

import com.ashalex.cinematics.api.Target;
import com.ashalex.cinematics.data.Codecs;
import com.ashalex.cinematics.timeline.Timeline;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.world.phys.Vec3;

import java.util.Optional;

public record PlayData(int id, float time, Optional<Float> releasedAt, long seed,
                       Optional<Target> source, Vec3 origin, Timeline timeline) {

    public static final Codec<PlayData> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Codec.INT.fieldOf("id").forGetter(PlayData::id),
            Codecs.TICKS.optionalFieldOf("time", 0f).forGetter(PlayData::time),
            Codecs.TICKS.optionalFieldOf("released_at").forGetter(PlayData::releasedAt),
            Codec.LONG.optionalFieldOf("seed", 0L).forGetter(PlayData::seed),
            Target.CODEC.optionalFieldOf("source").forGetter(PlayData::source),
            Codecs.POSITION.fieldOf("origin").forGetter(PlayData::origin),
            Timeline.CODEC.fieldOf("cinematic").forGetter(PlayData::timeline)
    ).apply(instance, PlayData::new));
}
