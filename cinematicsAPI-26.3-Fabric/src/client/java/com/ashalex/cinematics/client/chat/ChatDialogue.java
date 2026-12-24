package com.ashalex.cinematics.client.chat;

import com.ashalex.cinematics.effect.DialogueEffect;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public final class ChatDialogue {

    private static final Map<Long, TypedMessage> TYPING = new HashMap<>();

    public static void update(List<DialogueEffect.Line> lines) {
        Set<Long> playing = new HashSet<>();
        for (DialogueEffect.Line line : lines) {
            if (!line.effect().place().inChat()) continue;
            playing.add(line.id());
            TYPING.computeIfAbsent(line.id(), id -> new TypedMessage(line.effect().text())).type(line.typed());
        }
        TYPING.entrySet().removeIf(entry -> {
            if (playing.contains(entry.getKey())) return false;
            entry.getValue().finish();
            return true;
        });
    }

    private ChatDialogue() {}
}
