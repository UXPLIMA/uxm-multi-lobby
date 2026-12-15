package com.uxplima.multilobby.application.port;

import java.util.UUID;

import com.uxplima.multilobby.domain.Lobby;

public interface LobbyConnector {

    void connect(UUID player, Lobby lobby);
}
