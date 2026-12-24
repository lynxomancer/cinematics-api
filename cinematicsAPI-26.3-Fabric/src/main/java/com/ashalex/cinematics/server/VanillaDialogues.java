package com.ashalex.cinematics.server;

import com.ashalex.cinematics.camera.ActiveEffect;
import com.ashalex.cinematics.effect.DialogueEffect;
import net.minecraft.server.level.ServerPlayer;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

final class VanillaDialogues {

    private static final Map<ServerPlayer, VanillaDialogue> TALKING = new HashMap<>();

    static void update(Map<ServerPlayer, List<ActiveEffect>> effects) {
        Map<ServerPlayer, List<DialogueEffect.Line>> talking = new HashMap<>();
        effects.forEach((player, active) -> {
            List<DialogueEffect.Line> lines = DialogueEffect.lines(active);
            if (!lines.isEmpty()) talking.put(player, lines);
        });

        TALKING.values().removeIf(dialogue -> {
            if (talking.containsKey(dialogue.player)) return false;
            if (!dialogue.player.hasDisconnected()) dialogue.end();
            return true;
        });
        talking.forEach((player, lines) -> TALKING.computeIfAbsent(player, VanillaDialogue::new).update(lines));
    }

    static boolean isTalkingTo(ServerPlayer player) {
        return TALKING.containsKey(player);
    }

    static boolean isUsingActionBar(ServerPlayer player) {
        VanillaDialogue dialogue = TALKING.get(player);
        return dialogue != null && dialogue.isUsingActionBar();
    }

    static void clear() {
        TALKING.clear();
    }

    private VanillaDialogues() {}
}
