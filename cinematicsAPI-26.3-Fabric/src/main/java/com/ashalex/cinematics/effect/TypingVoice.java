package com.ashalex.cinematics.effect;

public final class TypingVoice {

    private static final int LETTERS_PER_BLIP = 2;

    private long speaking;
    private int heard;

    public boolean shouldBlip(DialogueEffect.Line line) {
        if (line.id() != speaking) {
            speaking = line.id();
            heard = 0;
        }
        int typed = line.typed();
        int blip = (typed + LETTERS_PER_BLIP - 1) / LETTERS_PER_BLIP;
        if (blip <= heard) return false;
        heard = blip;

        String letters = line.effect().text().getString();
        int last = letters.codePointAt(letters.offsetByCodePoints(0, typed - 1));
        return line.effect().volume() > 0f && Character.isLetterOrDigit(last);
    }

    public static float wobble(float pitch) {
        return pitch * (0.95f + (float) Math.random() * 0.1f);
    }
}
