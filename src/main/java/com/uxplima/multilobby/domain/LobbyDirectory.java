package com.uxplima.multilobby.domain;

import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

public final class LobbyDirectory {

    private static final LobbyDirectory EMPTY = new LobbyDirectory(List.of());

    private final List<Lobby> ordered;
    private final Map<LobbyId, Lobby> byId;

    public LobbyDirectory(Collection<Lobby> lobbies) {
        Objects.requireNonNull(lobbies, "lobbies");
        Map<LobbyId, Lobby> index = new LinkedHashMap<>();
        Map<Integer, LobbyId> slots = new LinkedHashMap<>();

        for (Lobby lobby : lobbies) {
            Objects.requireNonNull(lobby, "lobby");
            Lobby clash = index.putIfAbsent(lobby.id(), lobby);
            if (clash != null) {
                throw new IllegalArgumentException("two lobbies share the id " + lobby.id());
            }
            LobbyId slotClash = slots.putIfAbsent(lobby.slot(), lobby.id());
            if (slotClash != null) {
                throw new IllegalArgumentException(
                        "the lobbies " + slotClash + " and " + lobby.id() + " share the menu slot " + lobby.slot());
            }
        }
        this.byId = Map.copyOf(index);
        this.ordered = List.copyOf(index.values());
    }

    public static LobbyDirectory empty() {
        return EMPTY;
    }

    public List<Lobby> all() {
        return ordered;
    }

    public Optional<Lobby> find(LobbyId id) {
        Objects.requireNonNull(id, "id");
        return Optional.ofNullable(byId.get(id));
    }

    public boolean isEmpty() {
        return ordered.isEmpty();
    }

    public List<LobbyId> ids() {
        List<LobbyId> ids = new ArrayList<>(ordered.size());
        for (Lobby lobby : ordered) {
            ids.add(lobby.id());
        }
        return List.copyOf(ids);
    }
}
