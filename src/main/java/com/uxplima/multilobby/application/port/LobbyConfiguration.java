package com.uxplima.multilobby.application.port;

import java.time.Duration;
import java.util.Optional;

import com.uxplima.multilobby.domain.LobbyDirectory;
import com.uxplima.multilobby.domain.LobbyId;
import com.uxplima.multilobby.domain.WorldFilter;

public interface LobbyConfiguration {

    LobbyDirectory directory();

    Optional<LobbyId> currentLobby();

    Duration cooldown();

    Duration staleAfter();

    boolean hideLockedLobbies();

    boolean toolEnabled();

    WorldFilter toolWorlds();

    Optional<String> toolPermission();
}
