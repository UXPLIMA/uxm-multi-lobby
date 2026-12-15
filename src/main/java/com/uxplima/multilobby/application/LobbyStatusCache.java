package com.uxplima.multilobby.application;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.Collection;
import java.util.HashSet;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import com.uxplima.multilobby.application.port.LobbyStatusSource;
import com.uxplima.multilobby.domain.LobbyId;
import com.uxplima.multilobby.domain.LobbyStatus;

public final class LobbyStatusCache implements LobbyStatusSource.Sink {

    public record Reading(LobbyStatus status, Instant at) {

        public Reading {
            Objects.requireNonNull(status, "status");
            Objects.requireNonNull(at, "at");
        }
    }

    private final Clock clock;
    private final Map<LobbyId, Reading> readings = new ConcurrentHashMap<>();

    public LobbyStatusCache(Clock clock) {
        this.clock = Objects.requireNonNull(clock, "clock");
    }

    @Override
    public void accept(LobbyId lobby, LobbyStatus status) {
        Objects.requireNonNull(lobby, "lobby");
        Objects.requireNonNull(status, "status");
        readings.put(lobby, new Reading(status, clock.instant()));
    }

    public LobbyStatus statusOf(LobbyId lobby, Duration staleAfter) {
        Objects.requireNonNull(lobby, "lobby");
        Objects.requireNonNull(staleAfter, "staleAfter");
        Reading reading = readings.get(lobby);
        if (reading == null) {
            return LobbyStatus.Unknown.instance();
        }
        if (staleAfter.isZero() || staleAfter.isNegative()) {
            return reading.status();
        }
        Duration age = Duration.between(reading.at(), clock.instant());
        return age.compareTo(staleAfter) > 0 ? LobbyStatus.Offline.instance() : reading.status();
    }

    public int totalPlayers(Collection<LobbyId> lobbies, Duration staleAfter) {
        Objects.requireNonNull(lobbies, "lobbies");
        int total = 0;
        for (LobbyId lobby : lobbies) {
            total += statusOf(lobby, staleAfter).players();
        }
        return total;
    }

    public void retainOnly(Collection<LobbyId> keep) {
        Objects.requireNonNull(keep, "keep");
        Set<LobbyId> wanted = new HashSet<>(keep);
        readings.keySet().removeIf(id -> !wanted.contains(id));
    }
}
