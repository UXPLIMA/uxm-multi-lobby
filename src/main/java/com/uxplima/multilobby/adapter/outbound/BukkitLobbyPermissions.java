package com.uxplima.multilobby.adapter.outbound;

import java.util.Objects;
import java.util.UUID;

import org.bukkit.Server;
import org.bukkit.entity.Player;

import com.uxplima.multilobby.application.port.LobbyPermissions;
import org.jspecify.annotations.Nullable;

public final class BukkitLobbyPermissions implements LobbyPermissions {

    private final Server server;

    public BukkitLobbyPermissions(Server server) {
        this.server = Objects.requireNonNull(server, "server");
    }

    @Override
    public boolean has(UUID player, String node) {
        Objects.requireNonNull(player, "player");
        Objects.requireNonNull(node, "node");
        @Nullable Player online = server.getPlayer(player);
        return online != null && online.hasPermission(node);
    }
}
