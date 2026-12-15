package com.uxplima.multilobby.application;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

import com.uxplima.multilobby.application.port.LobbyConfiguration;
import com.uxplima.multilobby.domain.LoadBalancer;
import com.uxplima.multilobby.domain.Lobby;

public final class SendToBestLobby {

    private final LobbyConfiguration configuration;
    private final SendToLobby sendToLobby;
    private final LobbyStatusCache statuses;
    private final LoadBalancer balancer;

    public SendToBestLobby(
            LobbyConfiguration configuration,
            SendToLobby sendToLobby,
            LobbyStatusCache statuses,
            LoadBalancer balancer) {
        this.configuration = Objects.requireNonNull(configuration, "configuration");
        this.sendToLobby = Objects.requireNonNull(sendToLobby, "sendToLobby");
        this.statuses = Objects.requireNonNull(statuses, "statuses");
        this.balancer = Objects.requireNonNull(balancer, "balancer");
    }

    public SendOutcome run(UUID player) {
        Objects.requireNonNull(player, "player");

        List<Lobby> candidates = new ArrayList<>();
        for (Lobby lobby : configuration.directory().all()) {
            if (!sendToLobby.isCurrent(lobby) && sendToLobby.mayUse(player, lobby)) {
                candidates.add(lobby);
            }
        }

        Optional<Lobby> best = balancer.best(candidates, id -> statuses.statusOf(id, configuration.staleAfter()));
        return best.map(lobby -> sendToLobby.run(player, lobby)).orElseGet(SendOutcome.NothingAvailable::new);
    }
}
