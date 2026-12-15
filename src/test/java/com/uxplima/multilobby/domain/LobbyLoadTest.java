package com.uxplima.multilobby.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;

class LobbyLoadTest {

    @Test
    void aLobbyWithRoomIsOpenUntilTheBusyMark() {
        assertThat(LobbyLoad.of(false, LobbyStatus.of(49, 100), 100, 50)).isEqualTo(LobbyLoad.OPEN);
        assertThat(LobbyLoad.of(false, LobbyStatus.of(50, 100), 100, 50)).isEqualTo(LobbyLoad.BUSY);
        assertThat(LobbyLoad.of(false, LobbyStatus.of(99, 100), 100, 50)).isEqualTo(LobbyLoad.BUSY);
    }

    @Test
    void aLobbyAtItsMaximumIsFull() {
        assertThat(LobbyLoad.of(false, LobbyStatus.of(100, 100), 100, 50)).isEqualTo(LobbyLoad.FULL);
    }

    @Test
    void theConfiguredMaximumCountsWhenTheLobbyReportsNone() {
        assertThat(LobbyLoad.of(false, LobbyStatus.of(30, 0), 40, 50))
                .as("the proxy reports no maximum, so the configured 40 is what full means")
                .isEqualTo(LobbyLoad.BUSY);
        assertThat(LobbyLoad.of(false, LobbyStatus.of(30, 0), 100, 50)).isEqualTo(LobbyLoad.OPEN);
    }

    @Test
    void aLobbyNobodyCanReachIsClosed() {
        assertThat(LobbyLoad.of(false, LobbyStatus.Offline.instance(), 100, 50)).isEqualTo(LobbyLoad.CLOSED);
        assertThat(LobbyLoad.of(false, LobbyStatus.Unknown.instance(), 100, 50)).isEqualTo(LobbyLoad.CLOSED);
    }

    @Test
    void theLobbyThePlayerIsOnIsCurrentWhateverItsCount() {
        assertThat(LobbyLoad.of(true, LobbyStatus.of(100, 100), 100, 50)).isEqualTo(LobbyLoad.CURRENT);
        assertThat(LobbyLoad.of(true, LobbyStatus.Offline.instance(), 100, 50)).isEqualTo(LobbyLoad.CURRENT);
    }

    @Test
    void aBusyMarkOutsideOneToAHundredIsRefused() {
        assertThatThrownBy(() -> LobbyLoad.of(false, LobbyStatus.of(1, 10), 10, 0))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("busy-at-percent");
        assertThatThrownBy(() -> LobbyLoad.of(false, LobbyStatus.of(1, 10), 10, 101))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void theWordIsTheConfigKey() {
        assertThat(LobbyLoad.BUSY.word()).isEqualTo("busy");
    }
}
