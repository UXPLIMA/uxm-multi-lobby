package com.uxplima.multilobby.application;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

import com.uxplima.multilobby.application.port.LobbyConfiguration;
import com.uxplima.multilobby.domain.Lobby;
import com.uxplima.multilobby.domain.LobbyStatus;

public final class ListLobbies {

    public record LobbyCard(Lobby lobby, LobbyStatus status, boolean permitted, boolean current) {

        public LobbyCard {
            Objects.requireNonNull(lobby, "lobby");
            Objects.requireNonNull(status, "status");
        }
    }

    private final LobbyConfiguration configuration;
    private final SendToLobby sendToLobby;
    private final LobbyStatusCache statuses;

    public ListLobbies(LobbyConfiguration configuration, SendToLobby sendToLobby, LobbyStatusCache statuses) {
        this.configuration = Objects.requireNonNull(configuration, "configuration");
        this.sendToLobby = Objects.requireNonNull(sendToLobby, "sendToLobby");
        this.statuses = Objects.requireNonNull(statuses, "statuses");
    }

    public List<LobbyCard> run(UUID viewer) {
        Objects.requireNonNull(viewer, "viewer");
        boolean hideLocked = configuration.hideLockedLobbies();
        List<LobbyCard> cards = new ArrayList<>();

        for (Lobby lobby : configuration.directory().all()) {
            boolean permitted = sendToLobby.mayUse(viewer, lobby);
            if (!permitted && hideLocked) {
                continue;
            }
            cards.add(new LobbyCard(
                    lobby,
                    statuses.statusOf(lobby.id(), configuration.staleAfter()),
                    permitted,
                    sendToLobby.isCurrent(lobby)));
        }
        return List.copyOf(cards);
    }
}
