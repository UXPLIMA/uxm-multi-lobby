package com.uxplima.multilobby.adapter.inbound.gui;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.function.Supplier;

import org.bukkit.entity.Player;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;

import com.uxplima.multilobby.adapter.inbound.SendFeedback;
import com.uxplima.multilobby.adapter.outbound.PluginSettings;
import com.uxplima.multilobby.application.ListLobbies;
import com.uxplima.multilobby.application.SendOutcome;
import com.uxplima.multilobby.application.SendToBestLobby;
import com.uxplima.multilobby.application.SendToLobby;
import com.uxplima.multilobby.application.message.LobbyNames;
import com.uxplima.multilobby.domain.Lobby;
import com.uxplima.multilobby.domain.LobbyLoad;
import com.uxplima.multilobby.domain.LobbyStatus;
import com.uxplima.uxmlib.menu.binding.MenuBindings;
import com.uxplima.uxmlib.menu.runtime.MenuActionContext;
import com.uxplima.uxmlib.menu.runtime.MenuContext;
import com.uxplima.uxmlib.menu.spec.MenuSpec;
import com.uxplima.uxmlib.text.message.Messages;
import com.uxplima.uxmlib.text.style.Styler;

public final class LobbyMenu {

    public static final String MENU = "lobbies";

    private static final String SOURCE_LOBBIES = "lobby:lobbies";

    private static final String CONDITION_PERMITTED = "lobby:permitted";

    private static final String ACTION_JOIN = "lobby:join";
    private static final String ACTION_REFUSE = "lobby:refuse";
    private static final String ACTION_BEST = "lobby:best";

    private static final String PLACEHOLDER_NAME = "lobby";
    private static final String PLACEHOLDER_ID = "lobby_id";
    private static final String PLACEHOLDER_ICON = "lobby_icon";
    private static final String PLACEHOLDER_CURRENT = "lobby_current";
    private static final String PLACEHOLDER_PLAYERS_FACT = "lobby_players";
    private static final String PLACEHOLDER_STATUS_FACT = "lobby_status";
    private static final String PLACEHOLDER_PLAYERS = "players";
    private static final String PLACEHOLDER_MAXIMUM = "maximum";
    private static final String PLACEHOLDER_ACTION = "lobby_action";
    private static final String PLACEHOLDER_LOAD = "lobby_load";
    private static final String PLACEHOLDER_LOAD_ICON = "lobby_load_icon";

    private static final String FACT_PLAYERS = "players";

    private static final String NO_FACT = "";

    private final Windows windows;
    private final Messages messages;
    private final Styler styler;
    private final SendToLobby sendToLobby;
    private final SendToBestLobby sendToBestLobby;
    private final SendFeedback feedback;
    private final Supplier<PluginSettings.LoadIcons> loadIcons;

    public LobbyMenu(
            MenuBindings bindings,
            Windows windows,
            Messages messages,
            Styler styler,
            ListLobbies listLobbies,
            SendToLobby sendToLobby,
            SendToBestLobby sendToBestLobby,
            SendFeedback feedback,
            Supplier<PluginSettings.LoadIcons> loadIcons) {
        this.windows = Objects.requireNonNull(windows, "windows");
        this.messages = Objects.requireNonNull(messages, "messages");
        this.styler = Objects.requireNonNull(styler, "styler");
        this.sendToLobby = Objects.requireNonNull(sendToLobby, "sendToLobby");
        this.sendToBestLobby = Objects.requireNonNull(sendToBestLobby, "sendToBestLobby");
        this.feedback = Objects.requireNonNull(feedback, "feedback");
        this.loadIcons = Objects.requireNonNull(loadIcons, "loadIcons");
        Objects.requireNonNull(listLobbies, "listLobbies");
        Objects.requireNonNull(bindings, "bindings");

        bindings.list(SOURCE_LOBBIES, context -> rows(listLobbies, context));
        bindings.condition(CONDITION_PERMITTED, (context, args) -> card(context).permitted());
        bindings.action(ACTION_JOIN, this::join);
        bindings.action(ACTION_REFUSE, this::refuse);
        bindings.action(ACTION_BEST, this::best);
        bindings.placeholder(PLACEHOLDER_NAME, this::name);
        bindings.placeholder(PLACEHOLDER_ID, context -> lobby(context).id().value());
        bindings.placeholder(PLACEHOLDER_ICON, context -> lobby(context).icon());
        bindings.placeholder(
                PLACEHOLDER_CURRENT, context -> String.valueOf(card(context).current()));
        bindings.placeholder(PLACEHOLDER_PLAYERS_FACT, LobbyMenu::playersFact);
        bindings.placeholder(PLACEHOLDER_STATUS_FACT, LobbyMenu::statusFact);
        bindings.placeholder(
                PLACEHOLDER_PLAYERS,
                context -> String.valueOf(card(context).status().players()));
        bindings.placeholder(PLACEHOLDER_MAXIMUM, context -> String.valueOf(maximum(card(context))));
        bindings.placeholder(PLACEHOLDER_ACTION, LobbyMenu::actionState);
        bindings.placeholder(PLACEHOLDER_LOAD, context -> load(context).word());
        bindings.placeholder(
                PLACEHOLDER_LOAD_ICON, context -> this.loadIcons.get().of(load(context)));
    }

    public void open(Player player) {
        Objects.requireNonNull(player, "player");
        windows.open(player, MENU, null);
    }

    public static List<String> unplaced(MenuSpec spec, List<Lobby> lobbies) {
        Objects.requireNonNull(spec, "spec");
        Objects.requireNonNull(lobbies, "lobbies");
        Set<Integer> content = new LinkedHashSet<>();
        spec.items().values().stream()
                .filter(item -> item.list().isPresent())
                .forEach(item -> content.addAll(item.slots().slots()));
        List<String> found = new ArrayList<>();
        for (Lobby lobby : lobbies) {
            if (!content.contains(lobby.slot())) {
                found.add(lobby.id().value());
            }
        }
        return List.copyOf(found);
    }

    private static List<LobbyRow> rows(ListLobbies listLobbies, MenuContext context) {
        return listLobbies.run(context.viewer().getUniqueId()).stream()
                .map(LobbyRow::new)
                .toList();
    }

    private void join(MenuActionContext context) {
        Player player = context.player();
        Lobby lobby = lobby(context.context());
        player.closeInventory();
        feedback.report(player, sendToLobby.run(player.getUniqueId(), lobby));
    }

    private void refuse(MenuActionContext context) {
        Player player = context.player();
        feedback.report(player, new SendOutcome.NotPermitted(lobby(context.context())));
    }

    private void best(MenuActionContext context) {
        Player player = context.player();
        player.closeInventory();
        feedback.report(player, sendToBestLobby.run(player.getUniqueId()));
    }

    private String name(MenuContext context) {
        Player viewer = context.viewer();
        boolean smallCaps = styler.theme().smallCaps(messages.localeOf(viewer));
        return plain(messages.render(viewer, LobbyNames.of(lobby(context), smallCaps)));
    }

    private static String actionState(MenuContext context) {
        ListLobbies.LobbyCard card = card(context);
        if (card.current()) {
            return "current";
        }
        if (!card.permitted()) {
            return "locked";
        }
        return switch (card.status()) {
            case LobbyStatus.Online ignored -> "join";
            case LobbyStatus.Full ignored -> "full";
            case LobbyStatus.Offline ignored -> "offline";
            case LobbyStatus.Unknown ignored -> "unknown";
        };
    }

    private static String statusFact(MenuContext context) {
        return switch (card(context).status()) {
            case LobbyStatus.Online ignored -> "online";
            case LobbyStatus.Full ignored -> "full";
            case LobbyStatus.Offline ignored -> "offline";
            case LobbyStatus.Unknown ignored -> "unknown";
        };
    }

    private static String playersFact(MenuContext context) {
        LobbyStatus status = card(context).status();
        return status instanceof LobbyStatus.Online || status instanceof LobbyStatus.Full ? FACT_PLAYERS : NO_FACT;
    }

    private LobbyLoad load(MenuContext context) {
        ListLobbies.LobbyCard card = card(context);
        return LobbyLoad.of(
                card.current(), card.status(), maximum(card), loadIcons.get().busyAtPercent());
    }

    private static int maximum(ListLobbies.LobbyCard card) {
        return card.status().maximum() > 0
                ? card.status().maximum()
                : card.lobby().maximum();
    }

    private static String plain(Component words) {
        return PlainTextComponentSerializer.plainText().serialize(words);
    }

    private static ListLobbies.LobbyCard card(MenuContext context) {
        return context.entry(LobbyRow.class).card();
    }

    private static Lobby lobby(MenuContext context) {
        return card(context).lobby();
    }
}
