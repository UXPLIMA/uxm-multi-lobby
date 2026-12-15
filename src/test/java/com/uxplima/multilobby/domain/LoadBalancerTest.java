package com.uxplima.multilobby.domain;

import static com.uxplima.multilobby.domain.Lobbies.lobby;
import static org.assertj.core.api.Assertions.assertThat;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.junit.jupiter.api.Test;

class LoadBalancerTest {

    private final LoadBalancer balancer = new LoadBalancer();
    private final Map<LobbyId, LobbyStatus> statuses = new HashMap<>();

    @Test
    void theLeastLoadedLobbyWins() {
        Lobby busy = lobby("a", 0);
        Lobby quiet = lobby("b", 1);
        statuses.put(busy.id(), LobbyStatus.of(40, 50));
        statuses.put(quiet.id(), LobbyStatus.of(10, 50));

        assertThat(best(busy, quiet)).contains(quiet);
    }

    @Test
    void loadIsMeasuredAgainstCapacityNotHeadCount() {
        Lobby small = lobby("a", 0);
        Lobby large = lobby("b", 1);
        statuses.put(small.id(), LobbyStatus.of(5, 10));
        statuses.put(large.id(), LobbyStatus.of(20, 100));

        assertThat(best(small, large)).contains(large);
    }

    @Test
    void aHeavierWeightTakesMorePlayers() {
        Lobby plain = lobby("a", 0, 1.0d, Optional.empty());
        Lobby heavy = lobby("b", 1, 2.0d, Optional.empty());
        statuses.put(plain.id(), LobbyStatus.of(20, 100));
        statuses.put(heavy.id(), LobbyStatus.of(30, 100));

        assertThat(best(plain, heavy)).contains(heavy);
    }

    @Test
    void aZeroWeightLobbyIsNeverChosen() {
        Lobby manual = lobby("a", 0, 0.0d, Optional.empty());
        statuses.put(manual.id(), LobbyStatus.of(0, 50));

        assertThat(best(manual)).isEmpty();
    }

    @Test
    void fullOfflineAndUnknownLobbiesAreSkipped() {
        Lobby full = lobby("a", 0);
        Lobby offline = lobby("b", 1);
        Lobby unknown = lobby("c", 2);
        statuses.put(full.id(), LobbyStatus.of(50, 50));
        statuses.put(offline.id(), LobbyStatus.Offline.instance());
        statuses.put(unknown.id(), LobbyStatus.Unknown.instance());

        assertThat(best(full, offline, unknown)).isEmpty();
    }

    @Test
    void aTieGoesToTheLowerIdWhateverTheOrder() {
        Lobby first = lobby("alpha", 0);
        Lobby second = lobby("beta", 1);
        statuses.put(first.id(), LobbyStatus.of(0, 50));
        statuses.put(second.id(), LobbyStatus.of(0, 50));

        assertThat(best(second, first)).contains(first);
        assertThat(best(first, second)).contains(first);
    }

    @Test
    void anUnreportedMaximumFallsBackToTheConfiguredOne() {
        Lobby lobby = lobby("a", 0);

        assertThat(balancer.loadOf(lobby, LobbyStatus.of(25, 0))).isEqualTo(0.5d);
    }

    private Optional<Lobby> best(Lobby... lobbies) {
        return balancer.best(List.of(lobbies), statuses::get);
    }
}
