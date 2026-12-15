package com.uxplima.multilobby.domain;

import java.util.Locale;
import java.util.Objects;
import java.util.Set;
import java.util.TreeSet;

public record WorldFilter(WorldFilter.Mode mode, Set<String> worlds) {

    public enum Mode {
        EVERYWHERE,
        ONLY,
        EXCEPT
    }

    private static final WorldFilter EVERYWHERE = new WorldFilter(Mode.EVERYWHERE, Set.of());

    public WorldFilter {
        Objects.requireNonNull(mode, "mode");
        Objects.requireNonNull(worlds, "worlds");
        Set<String> folded = new TreeSet<>(String.CASE_INSENSITIVE_ORDER);
        for (String world : worlds) {
            Objects.requireNonNull(world, "world");
            if (!world.isBlank()) {
                folded.add(world.trim());
            }
        }
        worlds = Set.copyOf(folded);
    }

    public static WorldFilter everywhere() {
        return EVERYWHERE;
    }

    public boolean allows(String world) {
        Objects.requireNonNull(world, "world");
        return switch (mode) {
            case EVERYWHERE -> true;
            case ONLY -> contains(world);
            case EXCEPT -> !contains(world);
        };
    }

    private boolean contains(String world) {
        String wanted = world.trim().toLowerCase(Locale.ROOT);
        for (String listed : worlds) {
            if (listed.toLowerCase(Locale.ROOT).equals(wanted)) {
                return true;
            }
        }
        return false;
    }
}
