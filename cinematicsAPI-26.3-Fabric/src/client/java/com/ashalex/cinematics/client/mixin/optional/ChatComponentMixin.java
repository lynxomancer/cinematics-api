package com.ashalex.cinematics.client.mixin.optional;

import com.ashalex.cinematics.client.chat.Letters;
import com.ashalex.cinematics.client.chat.TypingChat;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.ChatComponent;
import net.minecraft.client.multiplayer.chat.GuiMessage;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

import java.util.List;

@Mixin(ChatComponent.class)
public abstract class ChatComponentMixin implements TypingChat {

    @Shadow
    @Final
    private Minecraft minecraft;

    @Shadow
    @Final
    private List<GuiMessage> allMessages;

    @Shadow
    @Final
    private List<GuiMessage.Line> trimmedMessages;

    @Shadow
    private int chatScrollbarPos;

    @Shadow
    protected abstract int getWidth();

    @Shadow
    protected abstract double getScale();

    @Override
    public GuiMessage cinematics$newest() {
        return allMessages.isEmpty() ? null : allMessages.getFirst();
    }

    @Override
    public GuiMessage cinematics$showLetters(GuiMessage message, int letters) {
        int inHistory = allMessages.indexOf(message);
        int row = 0;
        while (row < trimmedMessages.size() && trimmedMessages.get(row).parent() != message) row++;
        if (inHistory < 0 || row == trimmedMessages.size()) return null;

        GuiMessage fresh = new GuiMessage(minecraft.gui.hud.getGuiTicks(), message.content(), message.signature(), message.source(), message.tag());
        allMessages.set(inHistory, fresh);

        int rowsBefore = trimmedMessages.size();
        trimmedMessages.removeIf(line -> line.parent() == message);
        List<FormattedCharSequence> lines = fresh.splitLines(minecraft.font, Mth.floor(getWidth() / getScale()));
        int left = letters;
        for (int i = 0; i < lines.size() && (i == 0 || left > 0); i++) {
            FormattedCharSequence line = lines.get(i);
            int length = Letters.count(line);
            boolean last = i == lines.size() - 1 || left <= length;
            trimmedMessages.add(row, new GuiMessage.Line(fresh, Letters.first(line, left), last));
            left -= length;
        }
        if (chatScrollbarPos > 0) chatScrollbarPos = Math.max(0, chatScrollbarPos + trimmedMessages.size() - rowsBefore);
        return fresh;
    }
}
