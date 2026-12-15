package com.uxplima.multilobby.application.message;

import java.util.Objects;

import com.uxplima.multilobby.domain.Lobby;
import com.uxplima.uxmlib.text.message.MessageKey;
import com.uxplima.uxmlib.text.style.Typography;

public final class LobbyNames {

    private LobbyNames() {}

    public static MessageKey of(Lobby lobby, boolean smallCaps) {
        Objects.requireNonNull(lobby, "lobby");
        return MessageKey.of(
                "lobby." + lobby.id().value() + ".name", Typography.apply(lobby.fallbackName(), smallCaps));
    }
}
