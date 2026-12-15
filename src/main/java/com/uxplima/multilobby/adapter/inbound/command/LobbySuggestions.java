package com.uxplima.multilobby.adapter.inbound.command;

import java.util.Locale;
import java.util.Objects;
import java.util.concurrent.CompletableFuture;

import org.bukkit.entity.Player;

import io.papermc.paper.command.brigadier.CommandSourceStack;

import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import com.uxplima.multilobby.application.ListLobbies;
import com.uxplima.uxmlib.command.annotation.SuggestionSource;

public final class LobbySuggestions implements SuggestionSource {

    public static final String KEY = "multilobby-lobbies";

    private final ListLobbies listLobbies;

    public LobbySuggestions(ListLobbies listLobbies) {
        this.listLobbies = Objects.requireNonNull(listLobbies, "listLobbies");
    }

    @Override
    public CompletableFuture<Suggestions> suggest(
            CommandContext<CommandSourceStack> context, SuggestionsBuilder builder) {
        if (!(context.getSource().getSender() instanceof Player player)) {
            return builder.buildFuture();
        }
        String partial = builder.getRemaining().toLowerCase(Locale.ROOT);
        for (ListLobbies.LobbyCard card : listLobbies.run(player.getUniqueId())) {
            String id = card.lobby().id().value();
            if (card.permitted() && !card.current() && id.startsWith(partial)) {
                builder.suggest(id);
            }
        }
        return builder.buildFuture();
    }
}
