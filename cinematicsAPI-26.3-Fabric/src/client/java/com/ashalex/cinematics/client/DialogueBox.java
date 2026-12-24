package com.ashalex.cinematics.client;

import com.ashalex.cinematics.camera.ActiveEffect;
import com.ashalex.cinematics.client.chat.Letters;
import com.ashalex.cinematics.effect.DialogueEffect;
import com.ashalex.cinematics.effect.TypingVoice;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.ARGB;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.RandomSource;
import org.jspecify.annotations.Nullable;

import java.util.List;

public final class DialogueBox {

    private static final int WIDTH = 260;
    private static final int LINE_HEIGHT = 10;

    private static final TypingVoice VOICE = new TypingVoice();
    private static DialogueEffect.@Nullable Line shown;

    static void speak(List<DialogueEffect.Line> playing) {
        DialogueEffect.newest(playing).filter(VOICE::shouldBlip).ifPresent(line -> {
            DialogueEffect effect = line.effect();
            Minecraft.getInstance().getSoundManager().play(new SimpleSoundInstance(effect.voice(), SoundSource.VOICE,
                    effect.volume(), TypingVoice.wobble(effect.pitch()), RandomSource.create(), false, 0,
                    SoundInstance.Attenuation.NONE, 0, 0, 0, true));
        });
    }

    static void show(List<ActiveEffect> effects) {
        List<DialogueEffect.Line> lines = DialogueEffect.lines(effects);
        lines.removeIf(line -> !line.effect().place().onScreen());
        shown = DialogueEffect.newest(lines).orElse(null);
    }

    public static DialogueEffect.@Nullable Line shown() {
        return shown;
    }

    public static void draw(GuiGraphicsExtractor graphics) {
        if (shown == null) return;
        Font font = Minecraft.getInstance().font;
        List<FormattedCharSequence> lines = font.split(shown.effect().text(), Math.min(WIDTH, graphics.guiWidth() - 20));
        int y = graphics.guiHeight() - 78 - lines.size() * LINE_HEIGHT;
        int color = ARGB.white(Math.min(1f, shown.frame().weight()));
        int left = shown.typed();
        for (FormattedCharSequence line : lines) {
            if (left <= 0) return;
            graphics.text(font, Letters.first(line, left), (graphics.guiWidth() - font.width(line)) / 2, y, color);
            left -= Letters.count(line);
            y += LINE_HEIGHT;
        }
    }

    private DialogueBox() {}
}
