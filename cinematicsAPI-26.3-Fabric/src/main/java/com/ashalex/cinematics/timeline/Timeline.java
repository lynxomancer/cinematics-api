package com.ashalex.cinematics.timeline;

import com.ashalex.cinematics.camera.ActiveEffect;
import com.ashalex.cinematics.camera.EffectFrame;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import java.util.ArrayList;
import java.util.List;

public record Timeline(List<Clip> clips, boolean skippable, boolean modOnly) {

    private static final int MAX_STEPS = 2000;

    public static final Codec<Timeline> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Step.CODEC.listOf(0, MAX_STEPS).fieldOf("timeline").forGetter(timeline -> timeline.clips.stream().map(Step::of).toList()),
            Codec.BOOL.optionalFieldOf("skippable", false).forGetter(Timeline::skippable),
            Codec.BOOL.optionalFieldOf("mod_only", false).forGetter(Timeline::modOnly)
    ).apply(instance, Timeline::fromSteps));

    public Timeline {
        clips = List.copyOf(clips);
    }

    private static Timeline fromSteps(List<Step> steps, boolean skippable, boolean modOnly) {
        Placer placer = new Placer();
        return new Timeline(steps.stream().map(step -> step.place(placer)).toList(), skippable, modOnly);
    }

    public float length() {
        float length = 0f;
        for (Clip clip : clips) length = Math.max(length, clip.end());
        return length;
    }

    public boolean staysUntilReleased() {
        return clips.stream().anyMatch(clip -> clip.timing().stay());
    }

    public float releaseLength() {
        float longest = 0f;
        for (Clip clip : clips) {
            if (clip.timing().stay()) longest = Math.max(longest, clip.timing().easeOut());
        }
        return longest;
    }

    public List<ActiveEffect> activeAt(float time, float releasedAt, Scene scene, long seed, float partialTick) {
        List<ActiveEffect> active = new ArrayList<>();
        for (int i = 0; i < clips.size(); i++) {
            Clip clip = clips.get(i);
            float weight = clip.weightAt(time, releasedAt);
            if (weight <= 0f) continue;
            float seconds = (time - clip.start()) / 20f;
            active.add(new ActiveEffect(clip.effect(), new EffectFrame(seconds, weight, partialTick, seed + i * 31L, scene)));
        }
        return active;
    }
}
