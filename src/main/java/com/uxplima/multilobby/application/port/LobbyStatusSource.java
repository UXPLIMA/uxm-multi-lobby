package com.uxplima.multilobby.application.port;

import java.util.List;

import com.uxplima.multilobby.domain.Lobby;
import com.uxplima.multilobby.domain.LobbyId;
import com.uxplima.multilobby.domain.LobbyStatus;

public interface LobbyStatusSource {

    @FunctionalInterface
    interface Sink {

        void accept(LobbyId lobby, LobbyStatus status);
    }

    void refresh(List<Lobby> lobbies, Sink sink);

    default void close() {}
}
