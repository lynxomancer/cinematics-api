package com.ashalex.cinematics.timeline;

import com.ashalex.cinematics.data.Codecs;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import java.util.Optional;

record Step(Optional<Float> at, boolean with, float delay, Clip clip) {

    static final Codec<Step> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Codecs.TICKS.optionalFieldOf("at").forGetter(Step::at),
            Codec.BOOL.optionalFieldOf("with", false).forGetter(Step::with),
            Codecs.TICKS.optionalFieldOf("delay", 0f).forGetter(Step::delay),
            Clip.MAP_CODEC.forGetter(Step::clip)
    ).apply(instance, Step::new));

    static Step of(Clip clip) {
        return new Step(Optional.of(clip.start()), false, 0f, clip);
    }

    Clip place(Placer placer) {
        float length = clip.timing().length();
        if (at.isPresent()) return clip.startingAt(placer.at(at.get() + delay, length));
        return clip.startingAt(with ? placer.with(delay, length) : placer.next(delay, length));
    }
}
