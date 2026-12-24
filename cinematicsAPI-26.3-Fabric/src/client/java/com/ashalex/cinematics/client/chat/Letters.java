package com.ashalex.cinematics.client.chat;

import net.minecraft.util.FormattedCharSequence;

public final class Letters {

    public static FormattedCharSequence first(FormattedCharSequence line, int amount) {
        return output -> {
            int[] shown = {0};
            return line.accept((position, style, letter) -> shown[0]++ < amount && output.accept(position, style, letter));
        };
    }

    public static int count(FormattedCharSequence line) {
        int[] count = {0};
        line.accept((position, style, letter) -> {
            count[0]++;
            return true;
        });
        return count[0];
    }

    private Letters() {}
}
