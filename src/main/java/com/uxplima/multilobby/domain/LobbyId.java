package com.uxplima.multilobby.domain;

import java.util.Objects;
import java.util.regex.Pattern;

public record LobbyId(String value) implements Comparable<LobbyId> {

    private static final Pattern ALLOWED = Pattern.compile("[a-z0-9][a-z0-9_-]{0,31}");

    public LobbyId {
        Objects.requireNonNull(value, "value");
        if (!ALLOWED.matcher(value).matches()) {
            throw new IllegalArgumentException(
                    "a lobby id uses lower-case letters, digits, a hyphen and an underscore, "
                            + "starts with a letter or a digit, and is at most 32 characters, got: " + value);
        }
    }

    @Override
    public int compareTo(LobbyId other) {
        return value.compareTo(other.value);
    }

    @Override
    public String toString() {
        return value;
    }
}
