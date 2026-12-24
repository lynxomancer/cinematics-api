package com.ashalex.cinematics.client.chat;

import net.minecraft.client.multiplayer.chat.GuiMessage;

public interface TypingChat {
    GuiMessage cinematics$newest();

    GuiMessage cinematics$showLetters(GuiMessage message, int letters);
}
