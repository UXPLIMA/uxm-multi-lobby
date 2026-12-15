package com.uxplima.multilobby.application.port;

import java.util.UUID;

public interface LobbyPermissions {

    boolean has(UUID player, String node);
}
