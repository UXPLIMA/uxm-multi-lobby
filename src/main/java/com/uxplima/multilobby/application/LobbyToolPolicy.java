package com.uxplima.multilobby.application;

import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

import com.uxplima.multilobby.application.port.LobbyConfiguration;
import com.uxplima.multilobby.application.port.LobbyPermissions;

public final class LobbyToolPolicy {

    private final LobbyConfiguration configuration;
    private final LobbyPermissions permissions;

    public LobbyToolPolicy(LobbyConfiguration configuration, LobbyPermissions permissions) {
        this.configuration = Objects.requireNonNull(configuration, "configuration");
        this.permissions = Objects.requireNonNull(permissions, "permissions");
    }

    public boolean shouldHold(UUID player, String world) {
        Objects.requireNonNull(player, "player");
        Objects.requireNonNull(world, "world");
        if (!configuration.toolEnabled()) {
            return false;
        }
        if (!configuration.toolWorlds().allows(world)) {
            return false;
        }
        Optional<String> node = configuration.toolPermission();
        return node.isEmpty() || permissions.has(player, node.get());
    }
}
