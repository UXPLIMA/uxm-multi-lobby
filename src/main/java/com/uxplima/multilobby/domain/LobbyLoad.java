package com.uxplima.multilobby.domain;

import java.util.Locale;
import java.util.Objects;

public enum LobbyLoad {
    CURRENT,
    OPEN,
    BUSY,
    FULL,
    CLOSED;

    public static LobbyLoad of(boolean current, LobbyStatus status, int maximum, int busyAtPercent) {
        Objects.requireNonNull(status, "status");
        requireBusyMark(busyAtPercent);
        if (current) {
            return CURRENT;
        }
        return switch (status) {
            case LobbyStatus.Full ignored -> FULL;
            case LobbyStatus.Offline ignored -> CLOSED;
            case LobbyStatus.Unknown ignored -> CLOSED;
            case LobbyStatus.Online online ->
                maximum > 0 && (long) online.players() * 100 >= (long) busyAtPercent * maximum ? BUSY : OPEN;
        };
    }

    public String word() {
        return name().toLowerCase(Locale.ROOT);
    }

    public static int requireBusyMark(int busyAtPercent) {
        if (busyAtPercent < 1 || busyAtPercent > 100) {
            throw new IllegalArgumentException("menu.busy-at-percent must be within 1 to 100, got: " + busyAtPercent);
        }
        return busyAtPercent;
    }
}
