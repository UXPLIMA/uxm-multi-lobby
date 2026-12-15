package com.uxplima.multilobby.adapter.inbound;

import java.util.Objects;

import org.bukkit.Material;

import org.jspecify.annotations.Nullable;

public final class LobbyIcons {

    private LobbyIcons() {}

    public static Material material(String name, Material fallback) {
        Objects.requireNonNull(name, "name");
        Objects.requireNonNull(fallback, "fallback");
        @Nullable Material matched = Material.matchMaterial(name);
        return matched == null ? fallback : matched;
    }
}
