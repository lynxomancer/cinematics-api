package com.ashalex.cinematics.client.chat;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.ChatComponent;
import net.minecraft.client.multiplayer.chat.GuiMessage;
import net.minecraft.network.chat.Component;

public final class TypedMessage {

    private final TypingChat chat;
    private final int length;
    private GuiMessage message;
    private int shown = -1;

    public TypedMessage(Component text) {
        ChatComponent vanillaChat = Minecraft.getInstance().gui.hud.getChat();
        this.chat = (Object) vanillaChat instanceof TypingChat typing ? typing : null;
        GuiMessage before = chat == null ? null : chat.cinematics$newest();
        vanillaChat.addClientSystemMessage(text);
        GuiMessage newest = chat == null ? null : chat.cinematics$newest();
        this.message = newest == before ? null : newest;
        String letters = text.getString();
        this.length = letters.codePointCount(0, letters.length());
    }

    public void type(int letters) {
        int wanted = letters >= length ? Integer.MAX_VALUE : letters;
        if (message == null || wanted == shown) return;
        shown = wanted;
        message = chat.cinematics$showLetters(message, wanted);
    }

    public void finish() {
        type(Integer.MAX_VALUE);
    }
}
