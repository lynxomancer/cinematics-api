package com.ashalex.cinematics.server;

import com.ashalex.cinematics.effect.DialogueEffect;
import com.ashalex.cinematics.effect.TypingVoice;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.network.protocol.game.ClientboundSoundPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.phys.Vec3;

import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

public final class VanillaDialogue {

    private static final int LETTERS_THAT_FIT = 45;

    final ServerPlayer player;
    private final TypingVoice voice = new TypingVoice();
    private final Map<Long, Component> notInChatYet = new LinkedHashMap<>();
    private final Set<Long> inChat = new HashSet<>();
    private long line;
    private int typed;
    private int ticksSinceSent;
    private boolean usingActionBar;

    VanillaDialogue(ServerPlayer player) {
        this.player = player;
    }

    void update(List<DialogueEffect.Line> lines) {
        List<DialogueEffect.Line> onScreen = lines.stream().filter(line -> line.effect().place().onScreen()).toList();
        if (onScreen.isEmpty()) {
            clearActionBar();
        } else {
            type(DialogueEffect.newest(onScreen).orElseThrow());
        }
        updateChat(lines);
    }

    private void updateChat(List<DialogueEffect.Line> lines) {
        Set<Long> playing = new HashSet<>();
        for (DialogueEffect.Line line : lines) {
            if (!line.effect().place().inChat()) continue;
            if (line.effect().place().onScreen() && line.typed() < line.effect().length()) playing.add(line.id());
            if (inChat.add(line.id())) notInChatYet.put(line.id(), line.effect().text());
        }
        notInChatYet.entrySet().removeIf(entry -> {
            if (playing.contains(entry.getKey())) return false;
            player.sendSystemMessage(entry.getValue());
            return true;
        });
    }

    private void type(DialogueEffect.Line current) {
        usingActionBar = true;
        int letters = current.typed();
        boolean changed = letters != typed || current.id() != line;
        if (changed || ++ticksSinceSent >= 30) {
            line = current.id();
            typed = letters;
            ticksSinceSent = 0;
            player.sendOverlayMessage(visiblePart(current.effect().text(), letters));
        }
        if (voice.shouldBlip(current)) speak(current.effect());
    }

    void end() {
        updateChat(List.of());
        clearActionBar();
    }

    boolean isUsingActionBar() {
        return usingActionBar;
    }

    private void clearActionBar() {
        if (!usingActionBar) return;
        usingActionBar = false;
        player.sendOverlayMessage(Component.empty());
    }

    private void speak(DialogueEffect effect) {
        Vec3 ear = VanillaCameras.viewpoint(player);
        player.connection.send(new ClientboundSoundPacket(Holder.direct(SoundEvent.createVariableRangeEvent(effect.voice())),
                SoundSource.VOICE, ear.x, ear.y, ear.z, effect.volume(), TypingVoice.wobble(effect.pitch()), player.getRandom().nextLong()));
    }

    public static Component visiblePart(Component text, int typed) {
        int[] letters = text.getString().codePoints().toArray();
        int start = 0;
        while (typed - start > LETTERS_THAT_FIT) {
            int next = start;
            while (next < typed && !Character.isWhitespace(letters[next])) next++;
            start = next < typed ? next + 1 : typed - LETTERS_THAT_FIT;
        }
        return cut(text, start, typed);
    }

    private static Component cut(Component text, int from, int to) {
        MutableComponent result = Component.empty();
        int[] position = {0};
        text.visit((style, part) -> {
            int[] letters = part.codePoints().toArray();
            int start = Math.clamp(from - position[0], 0, letters.length);
            int end = Math.clamp(to - position[0], 0, letters.length);
            position[0] += letters.length;
            if (end > start) {
                String shown = new String(letters, start, end - start).replace('\n', ' ');
                result.append(Component.literal(shown).withStyle(style));
            }
            return Optional.empty();
        }, Style.EMPTY);
        return result;
    }
}
