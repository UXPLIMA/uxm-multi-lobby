package com.uxplima.multilobby.adapter.inbound.command;

import org.bukkit.entity.Player;

import com.uxplima.uxmlib.command.Sender;

final class Players {

    private Players() {}

    static Player of(Sender sender) {
        if (sender.bukkit() instanceof Player player) {
            return player;
        }
        throw new IllegalStateException(
                "a player-only command reached a " + sender.bukkit().getClass());
    }
}
