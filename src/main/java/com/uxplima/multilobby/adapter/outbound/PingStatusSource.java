package com.uxplima.multilobby.adapter.outbound;

import java.time.Duration;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

import com.uxplima.multilobby.application.port.LobbyStatusSource;
import com.uxplima.multilobby.domain.Lobby;
import com.uxplima.multilobby.domain.LobbyStatus;

public final class PingStatusSource implements LobbyStatusSource {

    private final ServerListPing ping;
    private final Duration timeout;

    public PingStatusSource(ServerListPing ping, Duration timeout) {
        this.ping = Objects.requireNonNull(ping, "ping");
        this.timeout = Objects.requireNonNull(timeout, "timeout");
    }

    @Override
    public void refresh(List<Lobby> lobbies, Sink sink) {
        Objects.requireNonNull(lobbies, "lobbies");
        Objects.requireNonNull(sink, "sink");
        for (Lobby lobby : lobbies) {
            Optional<ServerListPing.Answer> answer = ping.query(lobby.host(), lobby.port(), timeout);
            sink.accept(lobby.id(), read(lobby, answer));
        }
    }

    private static LobbyStatus read(Lobby lobby, Optional<ServerListPing.Answer> answer) {
        if (answer.isEmpty()) {
            return LobbyStatus.Offline.instance();
        }
        ServerListPing.Answer reported = answer.get();
        int maximum = reported.maximum() > 0 ? Math.min(reported.maximum(), lobby.maximum()) : lobby.maximum();
        return LobbyStatus.of(reported.players(), maximum);
    }
}
