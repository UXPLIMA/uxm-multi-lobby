package com.uxplima.multilobby.adapter.outbound;

import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.Objects;
import java.util.UUID;

import org.bukkit.Server;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;

import com.uxplima.multilobby.application.port.LobbyConnector;
import com.uxplima.multilobby.domain.Lobby;
import org.jspecify.annotations.Nullable;

public final class BungeeLobbyConnector implements LobbyConnector {

    public static final String CHANNEL = "BungeeCord";

    private static final String CONNECT = "Connect";

    private final Plugin plugin;
    private final Server server;

    public BungeeLobbyConnector(Plugin plugin, Server server) {
        this.plugin = Objects.requireNonNull(plugin, "plugin");
        this.server = Objects.requireNonNull(server, "server");
    }

    @Override
    public void connect(UUID player, Lobby lobby) {
        Objects.requireNonNull(player, "player");
        Objects.requireNonNull(lobby, "lobby");
        @Nullable Player online = server.getPlayer(player);
        if (online == null) {
            return;
        }
        online.sendPluginMessage(plugin, CHANNEL, connectFrame(lobby.proxyName()));
    }

    static byte[] connectFrame(String proxyName) {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        try (DataOutputStream out = new DataOutputStream(bytes)) {
            out.writeUTF(CONNECT);
            out.writeUTF(proxyName);
        } catch (IOException impossible) {
            throw new UncheckedIOException(impossible);
        }
        return bytes.toByteArray();
    }
}
