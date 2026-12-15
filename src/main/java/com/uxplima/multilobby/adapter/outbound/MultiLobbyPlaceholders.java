package com.uxplima.multilobby.adapter.outbound;

import java.util.Locale;
import java.util.Objects;
import java.util.function.BiFunction;

import org.bukkit.OfflinePlayer;

import com.uxplima.multilobby.application.LobbyStatusCache;
import com.uxplima.multilobby.application.port.LobbyConfiguration;
import com.uxplima.multilobby.domain.Lobby;
import com.uxplima.multilobby.domain.LobbyId;
import com.uxplima.multilobby.domain.LobbyStatus;
import com.uxplima.uxmlib.hook.placeholder.PlaceholderProvider;
import org.jspecify.annotations.Nullable;

public final class MultiLobbyPlaceholders implements PlaceholderProvider {

    public static final String IDENTIFIER = "uxmmultilobby";

    private static final String PLAYERS = "players_";
    private static final String MAXIMUM = "maximum_";
    private static final String STATUS = "status_";

    private final LobbyConfiguration configuration;
    private final LobbyStatusCache statuses;

    public MultiLobbyPlaceholders(LobbyConfiguration configuration, LobbyStatusCache statuses) {
        this.configuration = Objects.requireNonNull(configuration, "configuration");
        this.statuses = Objects.requireNonNull(statuses, "statuses");
    }

    @Override
    public @Nullable String onRequest(@Nullable OfflinePlayer player, String parameter) {
        String wanted = parameter.toLowerCase(Locale.ROOT);
        if (wanted.equals("total")) {
            return String.valueOf(
                    statuses.totalPlayers(configuration.directory().ids(), configuration.staleAfter()));
        }
        if (wanted.equals("lobbies")) {
            return String.valueOf(configuration.directory().all().size());
        }
        if (wanted.startsWith(PLAYERS)) {
            return read(wanted.substring(PLAYERS.length()), (lobby, status) -> String.valueOf(status.players()));
        }
        if (wanted.startsWith(MAXIMUM)) {
            return read(
                    wanted.substring(MAXIMUM.length()),
                    (lobby, status) -> String.valueOf(status.maximum() > 0 ? status.maximum() : lobby.maximum()));
        }
        if (wanted.startsWith(STATUS)) {
            return read(wanted.substring(STATUS.length()), (lobby, status) -> name(status));
        }
        return null;
    }

    private @Nullable String read(String rawId, BiFunction<Lobby, LobbyStatus, String> answer) {
        LobbyId id;
        try {
            id = new LobbyId(rawId);
        } catch (IllegalArgumentException notAnId) {
            return null;
        }
        return configuration
                .directory()
                .find(id)
                .map(lobby -> answer.apply(lobby, statuses.statusOf(id, configuration.staleAfter())))
                .orElse(null);
    }

    private static String name(LobbyStatus status) {
        return switch (status) {
            case LobbyStatus.Online ignored -> "online";
            case LobbyStatus.Full ignored -> "full";
            case LobbyStatus.Offline ignored -> "offline";
            case LobbyStatus.Unknown ignored -> "unknown";
        };
    }
}
