package com.uxplima.multilobby.adapter.outbound;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;

import org.bukkit.Server;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;
import org.bukkit.plugin.messaging.PluginMessageListener;

import com.uxplima.multilobby.application.port.LobbyStatusSource;
import com.uxplima.multilobby.domain.Lobby;
import com.uxplima.multilobby.domain.LobbyId;
import com.uxplima.multilobby.domain.LobbyStatus;
import com.uxplima.uxmlib.scheduler.Scheduler;
import org.jspecify.annotations.Nullable;

public final class ProxyStatusSource implements LobbyStatusSource, PluginMessageListener {

    private static final String PLAYER_COUNT = "PlayerCount";

    private final Plugin plugin;
    private final Server server;
    private final Scheduler scheduler;

    private final Map<String, LobbyId> byProxyName = new ConcurrentHashMap<>();
    private volatile @Nullable Sink sink;

    public ProxyStatusSource(Plugin plugin, Server server, Scheduler scheduler) {
        this.plugin = Objects.requireNonNull(plugin, "plugin");
        this.server = Objects.requireNonNull(server, "server");
        this.scheduler = Objects.requireNonNull(scheduler, "scheduler");
    }

    @Override
    public void refresh(List<Lobby> lobbies, Sink target) {
        Objects.requireNonNull(lobbies, "lobbies");
        this.sink = Objects.requireNonNull(target, "target");

        Map<String, LobbyId> names = new HashMap<>();
        for (Lobby lobby : lobbies) {
            names.put(lobby.proxyName(), lobby.id());
        }
        byProxyName.keySet().retainAll(names.keySet());
        byProxyName.putAll(names);

        List<Lobby> asked = List.copyOf(lobbies);
        scheduler.global(() -> ask(asked));
    }

    private void ask(List<Lobby> lobbies) {
        @Nullable Player carrier = anyPlayer();
        if (carrier == null) {
            return;
        }
        scheduler.entity(carrier, () -> {
            for (Lobby lobby : lobbies) {
                carrier.sendPluginMessage(plugin, BungeeLobbyConnector.CHANNEL, requestFrame(lobby.proxyName()));
            }
        });
    }

    @Override
    public void onPluginMessageReceived(String channel, Player player, byte[] message) {
        Objects.requireNonNull(channel, "channel");
        Objects.requireNonNull(message, "message");
        if (!BungeeLobbyConnector.CHANNEL.equals(channel)) {
            return;
        }
        @Nullable Sink target = sink;
        if (target == null) {
            return;
        }
        read(message, target);
    }

    void read(byte[] message, Sink target) {
        try (DataInputStream in = new DataInputStream(new ByteArrayInputStream(message))) {
            if (!PLAYER_COUNT.equals(in.readUTF())) {
                return;
            }
            String proxyName = in.readUTF();
            int players = in.readInt();
            @Nullable LobbyId lobby = byProxyName.get(proxyName);
            if (lobby == null) {
                return;
            }
            target.accept(lobby, LobbyStatus.of(Math.max(0, players), 0));
        } catch (IOException truncated) {
            // ignored
        }
    }

    static byte[] requestFrame(String proxyName) {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        try (DataOutputStream out = new DataOutputStream(bytes)) {
            out.writeUTF(PLAYER_COUNT);
            out.writeUTF(proxyName);
        } catch (IOException impossible) {
            throw new UncheckedIOException(impossible);
        }
        return bytes.toByteArray();
    }

    private @Nullable Player anyPlayer() {
        for (Player player : server.getOnlinePlayers()) {
            return player;
        }
        return null;
    }
}
