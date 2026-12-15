package com.uxplima.multilobby.application;

import java.time.Duration;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

import com.uxplima.multilobby.application.port.LobbyConfiguration;
import com.uxplima.multilobby.application.port.LobbyConnector;
import com.uxplima.multilobby.application.port.LobbyPermissions;
import com.uxplima.multilobby.domain.Lobby;
import com.uxplima.multilobby.domain.LobbyId;
import com.uxplima.multilobby.domain.LobbyStatus;
import com.uxplima.uxmlib.common.PlayerCooldowns;

public final class SendToLobby {

    private final LobbyConfiguration configuration;
    private final LobbyPermissions permissions;
    private final LobbyStatusCache statuses;
    private final PlayerCooldowns cooldowns;
    private final LobbyConnector connector;

    public SendToLobby(
            LobbyConfiguration configuration,
            LobbyPermissions permissions,
            LobbyStatusCache statuses,
            PlayerCooldowns cooldowns,
            LobbyConnector connector) {
        this.configuration = Objects.requireNonNull(configuration, "configuration");
        this.permissions = Objects.requireNonNull(permissions, "permissions");
        this.statuses = Objects.requireNonNull(statuses, "statuses");
        this.cooldowns = Objects.requireNonNull(cooldowns, "cooldowns");
        this.connector = Objects.requireNonNull(connector, "connector");
    }

    public SendOutcome byName(UUID player, String rawName) {
        Objects.requireNonNull(player, "player");
        Objects.requireNonNull(rawName, "rawName");
        LobbyId id;
        try {
            id = new LobbyId(rawName.trim().toLowerCase(java.util.Locale.ROOT));
        } catch (IllegalArgumentException notAnId) {
            return new SendOutcome.NoSuchLobby(rawName);
        }
        return configuration
                .directory()
                .find(id)
                .map(lobby -> run(player, lobby))
                .orElseGet(() -> new SendOutcome.NoSuchLobby(rawName));
    }

    public SendOutcome run(UUID player, Lobby lobby) {
        Objects.requireNonNull(player, "player");
        Objects.requireNonNull(lobby, "lobby");

        if (isCurrent(lobby)) {
            return new SendOutcome.AlreadyThere(lobby);
        }
        if (!mayUse(player, lobby)) {
            return new SendOutcome.NotPermitted(lobby);
        }

        LobbyStatus status = statuses.statusOf(lobby.id(), configuration.staleAfter());
        SendOutcome refusal =
                switch (status) {
                    case LobbyStatus.Offline ignored -> new SendOutcome.Unreachable(lobby);
                    case LobbyStatus.Unknown ignored -> new SendOutcome.Unreachable(lobby);
                    case LobbyStatus.Full full -> new SendOutcome.Full(lobby, full.players(), full.maximum());
                    case LobbyStatus.Online ignored -> null;
                };
        if (refusal != null) {
            return refusal;
        }

        Duration waiting = cooldowns.take(player, configuration.cooldown());
        if (!waiting.isZero()) {
            return new SendOutcome.OnCooldown(waiting);
        }

        connector.connect(player, lobby);
        return new SendOutcome.Connecting(lobby);
    }

    public boolean mayUse(UUID player, Lobby lobby) {
        Objects.requireNonNull(player, "player");
        Objects.requireNonNull(lobby, "lobby");
        Optional<String> node = lobby.permission();
        return node.isEmpty() || permissions.has(player, node.get());
    }

    public boolean isCurrent(Lobby lobby) {
        Objects.requireNonNull(lobby, "lobby");
        return configuration
                .currentLobby()
                .filter(current -> current.equals(lobby.id()))
                .isPresent();
    }
}
