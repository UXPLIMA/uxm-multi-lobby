package com.uxplima.multilobby.application;

import static com.uxplima.multilobby.domain.Lobbies.lobby;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.tuple;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import com.uxplima.multilobby.application.port.LobbyConfiguration;
import com.uxplima.multilobby.application.port.LobbyConnector;
import com.uxplima.multilobby.application.port.LobbyPermissions;
import com.uxplima.multilobby.domain.LoadBalancer;
import com.uxplima.multilobby.domain.Lobby;
import com.uxplima.multilobby.domain.LobbyDirectory;
import com.uxplima.multilobby.domain.LobbyId;
import com.uxplima.multilobby.domain.LobbyStatus;
import com.uxplima.multilobby.domain.WorldFilter;
import com.uxplima.uxmlib.common.PlayerCooldowns;
import org.junit.jupiter.api.Test;

class SendToLobbyTest {

    private static final UUID PLAYER = UUID.fromString("00000000-0000-0000-0000-000000000001");

    private final Lobby here = lobby("here", 0);
    private final Lobby open = lobby("open", 1);
    private final Lobby vip = lobby("vip", 2, 1.0d, Optional.of("uxmmultilobby.lobby.vip"));

    private final MutableClock clock = new MutableClock();
    private final Settings settings = new Settings(new LobbyDirectory(List.of(here, open, vip)));
    private final Set<String> granted = new HashSet<>();
    private final List<Lobby> connected = new ArrayList<>();
    private final LobbyStatusCache statuses = new LobbyStatusCache(clock);
    private final LobbyPermissions permissions = (player, node) -> granted.contains(node);
    private final LobbyConnector connector = (player, lobby) -> connected.add(lobby);
    private final SendToLobby send = new SendToLobby(
            settings, permissions, statuses, PlayerCooldowns.withClock(() -> clock.millis()), connector);

    @Test
    void anOnlineLobbyConnectsThePlayer() {
        statuses.accept(open.id(), LobbyStatus.of(3, 50));

        assertThat(send.run(PLAYER, open)).isEqualTo(new SendOutcome.Connecting(open));
        assertThat(connected).containsExactly(open);
    }

    @Test
    void theCurrentLobbyAnswersAlreadyThere() {
        assertThat(send.run(PLAYER, here)).isEqualTo(new SendOutcome.AlreadyThere(here));
        assertThat(connected).isEmpty();
    }

    @Test
    void aLockedLobbyNeedsItsPermission() {
        statuses.accept(vip.id(), LobbyStatus.of(0, 50));

        assertThat(send.run(PLAYER, vip)).isEqualTo(new SendOutcome.NotPermitted(vip));

        granted.add("uxmmultilobby.lobby.vip");
        assertThat(send.run(PLAYER, vip)).isEqualTo(new SendOutcome.Connecting(vip));
    }

    @Test
    void anUnheardOrFullLobbyIsRefused() {
        assertThat(send.run(PLAYER, open)).isEqualTo(new SendOutcome.Unreachable(open));

        statuses.accept(open.id(), LobbyStatus.of(50, 50));
        assertThat(send.run(PLAYER, open)).isEqualTo(new SendOutcome.Full(open, 50, 50));
        assertThat(connected).isEmpty();
    }

    @Test
    void aStaleReadingCountsAsOffline() {
        statuses.accept(open.id(), LobbyStatus.of(3, 50));
        clock.advance(Duration.ofSeconds(31));

        assertThat(send.run(PLAYER, open)).isEqualTo(new SendOutcome.Unreachable(open));
    }

    @Test
    void aSecondSwitchWaitsOutTheCooldown() {
        statuses.accept(open.id(), LobbyStatus.of(3, 50));
        send.run(PLAYER, open);
        clock.advance(Duration.ofSeconds(1));

        assertThat(send.run(PLAYER, open)).isEqualTo(new SendOutcome.OnCooldown(Duration.ofSeconds(2)));

        clock.advance(Duration.ofSeconds(2));
        assertThat(send.run(PLAYER, open)).isInstanceOf(SendOutcome.Connecting.class);
    }

    @Test
    void aNameIsMatchedWithoutCase() {
        statuses.accept(open.id(), LobbyStatus.of(3, 50));

        assertThat(send.byName(PLAYER, " OPEN ")).isEqualTo(new SendOutcome.Connecting(open));
        assertThat(send.byName(PLAYER, "nowhere")).isEqualTo(new SendOutcome.NoSuchLobby("nowhere"));
        assertThat(send.byName(PLAYER, "not an id!")).isEqualTo(new SendOutcome.NoSuchLobby("not an id!"));
    }

    @Test
    void theBestLobbySkipsTheCurrentAndLockedOnes() {
        SendToBestLobby best = new SendToBestLobby(settings, send, statuses, new LoadBalancer());
        statuses.accept(here.id(), LobbyStatus.of(0, 50));
        statuses.accept(open.id(), LobbyStatus.of(40, 50));
        statuses.accept(vip.id(), LobbyStatus.of(0, 50));

        assertThat(best.run(PLAYER)).isEqualTo(new SendOutcome.Connecting(open));
    }

    @Test
    void theBestLobbySaysWhenNothingIsOpen() {
        SendToBestLobby best = new SendToBestLobby(settings, send, statuses, new LoadBalancer());

        assertThat(best.run(PLAYER)).isEqualTo(new SendOutcome.NothingAvailable());
    }

    @Test
    void theListMarksTheCurrentLobbyAndHidesLockedOnesWhenAsked() {
        ListLobbies list = new ListLobbies(settings, send, statuses);

        assertThat(list.run(PLAYER))
                .extracting(
                        card -> card.lobby().id().value(),
                        ListLobbies.LobbyCard::permitted,
                        ListLobbies.LobbyCard::current)
                .containsExactly(tuple("here", true, true), tuple("open", true, false), tuple("vip", false, false));

        settings.hideLocked = true;
        assertThat(list.run(PLAYER))
                .extracting(card -> card.lobby().id().value())
                .containsExactly("here", "open");
    }

    @Test
    void theToolIsHeldOnlyWhereAndByWhomItIsConfigured() {
        LobbyToolPolicy policy = new LobbyToolPolicy(settings, permissions);

        assertThat(policy.shouldHold(PLAYER, "lobby")).isTrue();
        assertThat(policy.shouldHold(PLAYER, "arena")).isFalse();

        settings.toolPermission = Optional.of("uxmmultilobby.tool");
        assertThat(policy.shouldHold(PLAYER, "lobby")).isFalse();
        granted.add("uxmmultilobby.tool");
        assertThat(policy.shouldHold(PLAYER, "lobby")).isTrue();

        settings.toolEnabled = false;
        assertThat(policy.shouldHold(PLAYER, "lobby")).isFalse();
    }

    @Test
    void theCacheTotalsAndForgetsLobbies() {
        statuses.accept(here.id(), LobbyStatus.of(4, 50));
        statuses.accept(open.id(), LobbyStatus.of(6, 50));

        assertThat(statuses.totalPlayers(List.of(here.id(), open.id(), vip.id()), Duration.ZERO))
                .isEqualTo(10);

        statuses.retainOnly(List.of(here.id()));
        assertThat(statuses.statusOf(open.id(), Duration.ZERO)).isEqualTo(LobbyStatus.Unknown.instance());
    }

    private static final class Settings implements LobbyConfiguration {
        private final LobbyDirectory directory;
        boolean hideLocked;
        boolean toolEnabled = true;
        Optional<String> toolPermission = Optional.empty();

        Settings(LobbyDirectory directory) {
            this.directory = directory;
        }

        @Override
        public LobbyDirectory directory() {
            return directory;
        }

        @Override
        public Optional<LobbyId> currentLobby() {
            return Optional.of(new LobbyId("here"));
        }

        @Override
        public Duration cooldown() {
            return Duration.ofSeconds(3);
        }

        @Override
        public Duration staleAfter() {
            return Duration.ofSeconds(30);
        }

        @Override
        public boolean hideLockedLobbies() {
            return hideLocked;
        }

        @Override
        public boolean toolEnabled() {
            return toolEnabled;
        }

        @Override
        public WorldFilter toolWorlds() {
            return new WorldFilter(WorldFilter.Mode.EXCEPT, Set.of("arena"));
        }

        @Override
        public Optional<String> toolPermission() {
            return toolPermission;
        }
    }

    private static final class MutableClock extends Clock {
        private Instant now = Instant.parse("2026-01-01T00:00:00Z");

        void advance(Duration by) {
            now = now.plus(by);
        }

        @Override
        public ZoneId getZone() {
            return ZoneOffset.UTC;
        }

        @Override
        public Clock withZone(ZoneId zone) {
            return this;
        }

        @Override
        public Instant instant() {
            return now;
        }
    }
}
