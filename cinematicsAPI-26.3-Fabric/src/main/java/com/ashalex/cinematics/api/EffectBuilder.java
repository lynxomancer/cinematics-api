package com.ashalex.cinematics.api;

import com.ashalex.cinematics.effect.Effect;
import com.ashalex.cinematics.effect.Timing;
import com.ashalex.cinematics.timeline.Clip;
import net.minecraft.server.level.ServerPlayer;

import java.util.Collection;

public abstract class EffectBuilder<T extends EffectBuilder<T>> {

    private Timing timing;

    protected EffectBuilder(Timing defaults) {
        this.timing = defaults;
    }

    protected abstract T self();

    protected abstract Effect effect();

    Clip clip() {
        return new Clip(effect(), timing, 0f).validated();
    }

    private T timing(Timing timing) {
        this.timing = timing;
        return self();
    }

    public T easeIn(float ticks) {
        return timing(new Timing(ticks, timing.hold(), timing.easeOut(), timing.stay(), timing.easing()));
    }

    public T hold(float ticks) {
        return timing(new Timing(timing.easeIn(), ticks, timing.easeOut(), timing.stay(), timing.easing()));
    }

    public T easeOut(float ticks) {
        return timing(new Timing(timing.easeIn(), timing.hold(), ticks, timing.stay(), timing.easing()));
    }

    public T untilReleased() {
        return timing(new Timing(timing.easeIn(), timing.hold(), timing.easeOut(), true, timing.easing()));
    }

    public T easing(Easing easing) {
        return timing(new Timing(timing.easeIn(), timing.hold(), timing.easeOut(), timing.stay(), easing));
    }

    public Sequence asSequence() {
        return new Sequence().then(this);
    }

    public CinematicHandle play() {
        return asSequence().play();
    }

    public CinematicHandle play(ServerPlayer... players) {
        return asSequence().play(players);
    }

    public CinematicHandle play(Collection<ServerPlayer> players) {
        return asSequence().play(players);
    }
}
