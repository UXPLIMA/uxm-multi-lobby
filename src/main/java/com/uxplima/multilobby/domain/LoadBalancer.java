package com.uxplima.multilobby.domain;

import java.util.Collection;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Function;

public final class LoadBalancer {

    public Optional<Lobby> best(Collection<Lobby> candidates, Function<LobbyId, LobbyStatus> statuses) {
        Objects.requireNonNull(candidates, "candidates");
        Objects.requireNonNull(statuses, "statuses");

        Lobby bestLobby = null;
        double bestLoad = Double.POSITIVE_INFINITY;
        int bestPlayers = Integer.MAX_VALUE;

        for (Lobby lobby : candidates) {
            Objects.requireNonNull(lobby, "lobby");
            if (!lobby.balanced()) {
                continue;
            }
            LobbyStatus status = Objects.requireNonNull(statuses.apply(lobby.id()), "status");
            if (!status.joinable()) {
                continue;
            }
            double load = loadOf(lobby, status);
            int players = status.players();
            if (load < bestLoad
                    || (load == bestLoad && players < bestPlayers)
                    || (load == bestLoad
                            && players == bestPlayers
                            && bestLobby != null
                            && lobby.id().compareTo(bestLobby.id()) < 0)) {
                bestLobby = lobby;
                bestLoad = load;
                bestPlayers = players;
            }
        }
        return Optional.ofNullable(bestLobby);
    }

    public double loadOf(Lobby lobby, LobbyStatus status) {
        Objects.requireNonNull(lobby, "lobby");
        Objects.requireNonNull(status, "status");
        int capacity = status.maximum() > 0 ? status.maximum() : lobby.maximum();
        return status.players() / (capacity * lobby.weight());
    }
}
