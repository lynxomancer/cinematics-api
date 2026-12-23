package com.ashalex.cinematics.timeline;

import com.ashalex.cinematics.api.CinematicHandle;
import com.ashalex.cinematics.api.Sequence;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public abstract class Session implements CinematicHandle {

    private enum State { WAITING, PLAYING, FINISHED, CANCELLED }

    private final Timeline timeline;
    private final List<Mark> marks;
    private final List<Runnable> finishActions;
    private final float length;

    private State state = State.WAITING;
    private float time;
    private float releasedAt = Float.POSITIVE_INFINITY;

    protected Session(Sequence sequence) {
        this.timeline = sequence.timeline();
        this.marks = new ArrayList<>(sequence.marks());
        this.finishActions = new ArrayList<>(sequence.finishActions());
        marks.sort(Comparator.comparingDouble(Mark::at));
        length = marks.isEmpty() ? timeline.length() : Math.max(timeline.length(), marks.getLast().at());
    }

    protected void beforeCancel() {}

    public final Timeline timeline() {
        return timeline;
    }

    public final float releasedAt() {
        return releasedAt;
    }

    protected final void wasReleasedAt(float tick) {
        releasedAt = tick;
    }

    public final void begin(float startTime) {
        if (state != State.WAITING) return;
        state = State.PLAYING;
        time = startTime;
        advance(0f);
    }

    public final void advance(float ticks) {
        if (!isActive()) return;
        float target = time + ticks;
        runMarksUntil(target);
        if (!isActive()) return;
        time = Math.max(time, target);
        if (isOver()) finish();
    }

    protected final void finishNow() {
        if (!isActive()) return;
        runMarksUntil(Float.POSITIVE_INFINITY);
        if (isActive()) finish();
    }

    private void runMarksUntil(float target) {
        while (isActive() && !marks.isEmpty() && marks.getFirst().at() <= target) {
            Mark mark = marks.removeFirst();
            time = Math.max(time, mark.at());
            mark.action().run();
        }
    }

    private boolean isOver() {
        if (time < length) return false;
        return !timeline.staysUntilReleased() || time >= releasedAt + timeline.releaseLength();
    }

    private void finish() {
        state = State.FINISHED;
        List.copyOf(finishActions).forEach(Runnable::run);
    }

    @Override
    public final boolean isActive() {
        return state == State.PLAYING;
    }

    @Override
    public final float elapsed() {
        return time;
    }

    @Override
    public final float length() {
        return length;
    }

    @Override
    public final void cancel() {
        if (!isActive()) return;
        beforeCancel();
        state = State.CANCELLED;
    }

    @Override
    public void release() {
        if (isActive() && releasedAt == Float.POSITIVE_INFINITY) releasedAt = time;
    }

    @Override
    public final CinematicHandle onFinish(Runnable action) {
        if (state == State.FINISHED) {
            action.run();
        } else {
            finishActions.add(action);
        }
        return this;
    }
}
