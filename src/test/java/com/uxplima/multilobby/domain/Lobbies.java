package com.uxplima.multilobby.domain;

import java.util.Optional;

public final class Lobbies {

    private Lobbies() {}

    public static Lobby lobby(String id, int slot) {
        return lobby(id, slot, 1.0d, Optional.empty());
    }

    public static Lobby lobby(String id, int slot, double weight, Optional<String> permission) {
        return new Lobby(new LobbyId(id), id, id, "127.0.0.1", 25565 + slot, 50, slot, "STONE", permission, weight);
    }
}
