package com.ashalex.cinematics.effect;

import com.ashalex.cinematics.camera.ActiveEffect;
import com.ashalex.cinematics.camera.CameraPose;
import com.ashalex.cinematics.camera.EffectFrame;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.resources.Identifier;
import net.minecraft.util.StringRepresentable;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

public record DialogueEffect(Component text, Place place, float speed, Identifier voice, float pitch, float volume) implements Effect {

    public static final float NORMAL_SPEED = 25f;
    public static final float NORMAL_VOLUME = 0.3f;
    public static final Identifier NORMAL_VOICE = Identifier.withDefaultNamespace("block.note_block.bit");

    private static final float TICKS_TO_READ = 40f;

    public enum Place implements StringRepresentable {
        SCREEN("screen"),
        CHAT("chat"),
        BOTH("both");

        public static final Codec<Place> CODEC = StringRepresentable.fromEnum(Place::values);

        private final String name;

        Place(String name) {
            this.name = name;
        }

        public boolean onScreen() {
            return this != CHAT;
        }

        public boolean inChat() {
            return this != SCREEN;
        }

        @Override
        public String getSerializedName() {
            return name;
        }
    }

    public static final MapCodec<DialogueEffect> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            ComponentSerialization.CODEC.fieldOf("text").forGetter(DialogueEffect::text),
            Place.CODEC.optionalFieldOf("place", Place.SCREEN).forGetter(DialogueEffect::place),
            Codec.floatRange(1f, 1000f).optionalFieldOf("speed", NORMAL_SPEED).forGetter(DialogueEffect::speed),
            Identifier.CODEC.optionalFieldOf("voice", NORMAL_VOICE).forGetter(DialogueEffect::voice),
            Codec.floatRange(0.5f, 2f).optionalFieldOf("pitch", 1f).forGetter(DialogueEffect::pitch),
            Codec.floatRange(0f, 1f).optionalFieldOf("volume", NORMAL_VOLUME).forGetter(DialogueEffect::volume)
    ).apply(instance, DialogueEffect::new));

    public record Line(DialogueEffect effect, EffectFrame frame) {

        public long id() {
            return frame.seed();
        }

        public int typed() {
            return Math.min(effect.length(), (int) (frame.seconds() * effect.speed));
        }
    }

    public static List<Line> lines(List<ActiveEffect> effects) {
        List<Line> lines = new ArrayList<>();
        for (ActiveEffect active : effects) {
            if (active.effect() instanceof DialogueEffect dialogue) lines.add(new Line(dialogue, active.frame()));
        }
        return lines;
    }

    public static Optional<Line> newest(List<Line> lines) {
        return lines.stream().min(Comparator.comparingDouble(line -> line.frame().seconds()));
    }

    public int length() {
        String letters = text.getString();
        return letters.codePointCount(0, letters.length());
    }

    public DialogueEffect withoutWords() {
        return new DialogueEffect(Component.empty(), place, speed, voice, pitch, volume);
    }

    @Override
    public Timing defaults() {
        Timing normal = type().defaults();
        return new Timing(normal.easeIn(), length() / speed * 20f + TICKS_TO_READ, normal.easeOut(), normal.stay(), normal.easing());
    }

    @Override
    public EffectType<?> type() {
        return EffectType.DIALOGUE;
    }

    @Override
    public void move(CameraPose pose, EffectFrame frame) {}
}
