package com.uxplima.multilobby.domain;

import static com.uxplima.multilobby.domain.Lobbies.lobby;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.List;
import java.util.Optional;
import java.util.Set;

import org.junit.jupiter.api.Test;

class LobbyDirectoryTest {

    @Test
    void lobbiesKeepTheirConfiguredOrder() {
        LobbyDirectory directory = new LobbyDirectory(List.of(lobby("zeta", 0), lobby("alpha", 1)));

        assertThat(directory.ids()).containsExactly(new LobbyId("zeta"), new LobbyId("alpha"));
        assertThat(directory.find(new LobbyId("alpha"))).isPresent();
        assertThat(directory.find(new LobbyId("missing"))).isEmpty();
    }

    @Test
    void twoLobbiesCannotShareAnIdOrASlot() {
        assertThatThrownBy(() -> new LobbyDirectory(List.of(lobby("a", 0), lobby("a", 1))))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new LobbyDirectory(List.of(lobby("a", 4), lobby("b", 4))))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("slot 4");
    }

    @Test
    void anIdIsLowerCaseAndShort() {
        assertThat(new LobbyId("lobby-1_a").value()).isEqualTo("lobby-1_a");
        assertThatThrownBy(() -> new LobbyId("Lobby")).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new LobbyId("-lobby")).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new LobbyId("a".repeat(33))).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void aLobbyRefusesBadNumbers() {
        assertThatThrownBy(() -> lobby("a", 54)).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> lobby("a", 0, -1.0d, Optional.empty())).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> lobby("a", 0, 1.0d, Optional.of(" "))).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void aStatusIsFullOnlyAtItsMaximum() {
        assertThat(LobbyStatus.of(49, 50).joinable()).isTrue();
        assertThat(LobbyStatus.of(50, 50)).isInstanceOf(LobbyStatus.Full.class);
        assertThat(LobbyStatus.of(500, 0).joinable()).isTrue();
        assertThat(LobbyStatus.Offline.instance().players()).isZero();
    }

    @Test
    void aWorldFilterIgnoresCaseAndBlanks() {
        WorldFilter only = new WorldFilter(WorldFilter.Mode.ONLY, Set.of("Lobby", " "));
        WorldFilter except = new WorldFilter(WorldFilter.Mode.EXCEPT, Set.of("arena"));

        assertThat(only.allows("lobby")).isTrue();
        assertThat(only.allows("world")).isFalse();
        assertThat(except.allows("ARENA")).isFalse();
        assertThat(except.allows("lobby")).isTrue();
        assertThat(WorldFilter.everywhere().allows("anything")).isTrue();
    }
}
