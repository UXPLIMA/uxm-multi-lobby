package com.uxplima.multilobby.application;

import java.time.Duration;
import java.util.Objects;

import com.uxplima.multilobby.domain.Lobby;

public sealed interface SendOutcome {

    record Connecting(Lobby lobby) implements SendOutcome {

        public Connecting {
            Objects.requireNonNull(lobby, "lobby");
        }
    }

    record AlreadyThere(Lobby lobby) implements SendOutcome {

        public AlreadyThere {
            Objects.requireNonNull(lobby, "lobby");
        }
    }

    record Unreachable(Lobby lobby) implements SendOutcome {

        public Unreachable {
            Objects.requireNonNull(lobby, "lobby");
        }
    }

    record Full(Lobby lobby, int players, int maximum) implements SendOutcome {

        public Full {
            Objects.requireNonNull(lobby, "lobby");
        }
    }

    record NotPermitted(Lobby lobby) implements SendOutcome {

        public NotPermitted {
            Objects.requireNonNull(lobby, "lobby");
        }
    }

    record OnCooldown(Duration remaining) implements SendOutcome {

        public OnCooldown {
            Objects.requireNonNull(remaining, "remaining");
        }
    }

    record NoSuchLobby(String name) implements SendOutcome {

        public NoSuchLobby {
            Objects.requireNonNull(name, "name");
        }
    }

    record NothingAvailable() implements SendOutcome {}
}
