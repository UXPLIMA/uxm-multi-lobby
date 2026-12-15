package com.uxplima.multilobby.domain;

import java.util.Objects;
import java.util.Optional;

public record Lobby(
        LobbyId id,
        String fallbackName,
        String proxyName,
        String host,
        int port,
        int maximum,
        int slot,
        String icon,
        Optional<String> permission,
        double weight) {

    public static final int LAST_SLOT = 53;

    public Lobby {
        Objects.requireNonNull(id, "id");
        Objects.requireNonNull(fallbackName, "fallbackName");
        Objects.requireNonNull(proxyName, "proxyName");
        Objects.requireNonNull(host, "host");
        Objects.requireNonNull(icon, "icon");
        Objects.requireNonNull(permission, "permission");

        requireText("fallback-name", fallbackName);
        requireText("proxy-name", proxyName);
        requireText("host", host);
        requireText("icon", icon);
        permission.ifPresent(node -> requireText("permission", node));

        if (port < 1 || port > 65535) {
            throw new IllegalArgumentException("the port of " + id + " must be within 1 to 65535, got: " + port);
        }
        if (maximum < 1) {
            throw new IllegalArgumentException("the maximum of " + id + " must be at least 1, got: " + maximum);
        }
        if (slot < 0 || slot > LAST_SLOT) {
            throw new IllegalArgumentException(
                    "the slot of " + id + " must be within 0 to " + LAST_SLOT + ", got: " + slot);
        }
        if (!Double.isFinite(weight) || weight < 0.0d) {
            throw new IllegalArgumentException("the weight of " + id + " must be zero or more, got: " + weight);
        }
    }

    public boolean balanced() {
        return weight > 0.0d;
    }

    private static void requireText(String field, String value) {
        if (value.isBlank()) {
            throw new IllegalArgumentException("the " + field + " of a lobby must not be blank");
        }
    }
}
