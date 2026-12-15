package com.uxplima.multilobby.domain;

/**
 * What is known about one lobby right now.
 *
 * <p>Four cases, not three. The brief names online, full and offline; {@link Unknown} is the fourth,
 * because a menu can open in the moment between enable and the first poll, and there is a real difference
 * between "we asked and nobody answered" and "we have not asked yet". Showing the first as the second
 * would tell a player a running lobby is down.
 *
 * <p>Sealed, so the compiler asks every menu, every placeholder and every use case what it does with a new
 * case rather than letting one of them fall through a default branch.
 */
public sealed interface LobbyStatus {

    record Unknown() implements LobbyStatus {

        private static final Unknown INSTANCE = new Unknown();

        public static Unknown instance() {
            return INSTANCE;
        }
    }

    record Offline() implements LobbyStatus {

        private static final Offline INSTANCE = new Offline();

        public static Offline instance() {
            return INSTANCE;
        }
    }

    record Online(int players, int maximum) implements LobbyStatus {

        public Online {
            requireCounts(players, maximum);
        }
    }

    record Full(int players, int maximum) implements LobbyStatus {

        public Full {
            requireCounts(players, maximum);
        }
    }

    static LobbyStatus of(int players, int maximum) {
        requireCounts(players, maximum);
        if (maximum > 0 && players >= maximum) {
            return new Full(players, maximum);
        }
        return new Online(players, maximum);
    }

    default int players() {
        return switch (this) {
            case Online online -> online.players();
            case Full full -> full.players();
            case Offline ignored -> 0;
            case Unknown ignored -> 0;
        };
    }

    default int maximum() {
        return switch (this) {
            case Online online -> online.maximum();
            case Full full -> full.maximum();
            case Offline ignored -> 0;
            case Unknown ignored -> 0;
        };
    }

    default boolean joinable() {
        return this instanceof Online;
    }

    private static void requireCounts(int players, int maximum) {
        if (players < 0) {
            throw new IllegalArgumentException("a player count must not be negative, got: " + players);
        }
        if (maximum < 0) {
            throw new IllegalArgumentException("a maximum must not be negative, got: " + maximum);
        }
    }
}
