package com.ashalex.cinematics.api;

import com.ashalex.cinematics.server.ServerCinematics;
import com.ashalex.cinematics.timeline.Clip;
import com.ashalex.cinematics.timeline.Mark;
import com.ashalex.cinematics.timeline.Placer;
import com.ashalex.cinematics.timeline.Timeline;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

public final class Sequence {

    private final Placer placer = new Placer();
    private final List<Clip> clips = new ArrayList<>();
    private final List<Mark> marks = new ArrayList<>();
    private final List<Runnable> finishActions = new ArrayList<>();
    private boolean skippable;
    private boolean modOnly;
    private Target source;

    Sequence() {}

    public static Sequence of(Timeline timeline) {
        Sequence sequence = new Sequence();
        sequence.clips.addAll(timeline.clips());
        sequence.skippable = timeline.skippable();
        sequence.modOnly = timeline.modOnly();
        sequence.placer.at(0f, timeline.length());
        return sequence;
    }

    public Sequence then(EffectBuilder<?>... effects) {
        return addAll(placer.next(0f, 0f), effects);
    }

    public Sequence at(float tick, EffectBuilder<?>... effects) {
        return addAll(placer.at(tick, 0f), effects);
    }

    public Sequence pause(float ticks) {
        placer.next(ticks, 0f);
        return this;
    }

    public Sequence thenRun(Runnable action) {
        return runAt(placer.end(), action);
    }

    public Sequence runAt(float tick, Runnable action) {
        marks.add(new Mark(tick, action));
        return this;
    }

    private Sequence addAll(float start, EffectBuilder<?>... effects) {
        for (EffectBuilder<?> effect : effects) {
            Clip clip = effect.clip().startingAt(start);
            placer.with(0f, clip.timing().length());
            clips.add(clip);
        }
        return this;
    }

    public Sequence skippable() {
        this.skippable = true;
        return this;
    }

    public Sequence modOnly() {
        this.modOnly = true;
        return this;
    }

    public Sequence source(Entity entity) {
        return source(Target.of(entity));
    }

    public Sequence source(Target target) {
        this.source = target;
        return this;
    }

    public Sequence onFinish(Runnable action) {
        finishActions.add(action);
        return this;
    }

    public CinematicHandle play() {
        return Cinematics.playLocally(this);
    }

    public CinematicHandle play(ServerPlayer... players) {
        return play(List.of(players));
    }

    public CinematicHandle play(Collection<ServerPlayer> players) {
        return ServerCinematics.play(this, players);
    }

    public Timeline timeline() {
        return new Timeline(clips, skippable, modOnly);
    }

    public Optional<Target> source() {
        return Optional.ofNullable(source);
    }

    public List<Mark> marks() {
        return marks;
    }

    public List<Runnable> finishActions() {
        return finishActions;
    }
}
