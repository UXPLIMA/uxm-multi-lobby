package com.uxplima.multilobby.adapter.inbound.gui;

import java.util.Objects;

import com.uxplima.multilobby.application.ListLobbies;
import com.uxplima.uxmlib.menu.eval.PinnedEntry;

record LobbyRow(ListLobbies.LobbyCard card) implements PinnedEntry {

    LobbyRow {
        Objects.requireNonNull(card, "card");
    }

    @Override
    public int pinnedSlot() {
        return card.lobby().slot();
    }
}
