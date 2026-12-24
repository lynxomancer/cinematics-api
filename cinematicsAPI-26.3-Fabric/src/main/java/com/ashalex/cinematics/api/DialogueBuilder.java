package com.ashalex.cinematics.api;

import com.ashalex.cinematics.effect.DialogueEffect;
import com.ashalex.cinematics.effect.EffectType;
import com.ashalex.cinematics.timeline.Clip;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

public final class DialogueBuilder extends EffectBuilder<DialogueBuilder> {

    private final Component text;
    private DialogueEffect.Place place;
    private float speed = DialogueEffect.NORMAL_SPEED;
    private Identifier voice = DialogueEffect.NORMAL_VOICE;
    private float pitch = 1f;
    private float volume = DialogueEffect.NORMAL_VOLUME;
    private boolean ownHold;

    DialogueBuilder(Component text, DialogueEffect.Place place) {
        super(EffectType.DIALOGUE.defaults());
        this.text = text;
        this.place = place;
    }

    public DialogueBuilder inChat() {
        if (place == DialogueEffect.Place.SCREEN) {
            place = DialogueEffect.Place.BOTH;
        }
        return this;
    }

    public DialogueBuilder speed(float lettersPerSecond) {
        this.speed = lettersPerSecond;
        return this;
    }

    public DialogueBuilder voice(Identifier sound) {
        this.voice = sound;
        return this;
    }

    public DialogueBuilder pitch(float pitch) {
        this.pitch = pitch;
        return this;
    }

    public DialogueBuilder volume(float volume) {
        this.volume = volume;
        return this;
    }

    public DialogueBuilder silent() {
        return volume(0f);
    }

    @Override
    public DialogueBuilder hold(float ticks) {
        ownHold = true;
        return super.hold(ticks);
    }

    @Override
    Clip clip() {
        if (!ownHold && speed > 0f) super.hold(effect().defaults().hold());
        return super.clip();
    }

    @Override
    protected DialogueBuilder self() {
        return this;
    }

    @Override
    protected DialogueEffect effect() {
        return new DialogueEffect(text, place, speed, voice, pitch, volume);
    }
}
