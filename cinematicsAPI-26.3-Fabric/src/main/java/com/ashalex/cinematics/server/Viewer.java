package com.ashalex.cinematics.server;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;

final class Viewer {

    final ServerPlayer player;
    final ServerLevel level;
    final boolean hasMod;
    boolean skipped;
    boolean hinted;
    int sneakTicks;

    Viewer(ServerPlayer player, boolean hasMod) {
        this.player = player;
        this.level = player.level();
        this.hasMod = hasMod;
    }

    boolean isGone() {
        return player.hasDisconnected() || player.isRemoved() || !player.isAlive() || player.level() != level;
    }
}
