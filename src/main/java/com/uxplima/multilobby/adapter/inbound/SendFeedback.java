package com.uxplima.multilobby.adapter.inbound;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.BiConsumer;

import org.bukkit.Server;
import org.bukkit.entity.Player;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;

import com.uxplima.multilobby.adapter.outbound.PluginSettings;
import com.uxplima.multilobby.application.SendOutcome;
import com.uxplima.multilobby.application.message.Feedback;
import com.uxplima.multilobby.application.message.LobbyNames;
import com.uxplima.multilobby.domain.Lobby;
import com.uxplima.uxmlib.condition.ItemStore;
import com.uxplima.uxmlib.condition.Wallet;
import com.uxplima.uxmlib.condition.action.ActionContext;
import com.uxplima.uxmlib.condition.action.ActionCostException;
import com.uxplima.uxmlib.condition.action.ActionList;
import com.uxplima.uxmlib.condition.wallet.BridgedWallet;
import com.uxplima.uxmlib.condition.wallet.Economies;
import com.uxplima.uxmlib.content.Operands;
import com.uxplima.uxmlib.scheduler.Scheduler;
import com.uxplima.uxmlib.text.Text;
import com.uxplima.uxmlib.text.message.MessageKey;
import com.uxplima.uxmlib.text.message.Messages;
import com.uxplima.uxmlib.text.style.Styler;

public final class SendFeedback {

    private final Server server;
    private final Scheduler scheduler;
    private final Messages messages;
    private final Styler styler;
    private final PluginSettings settings;

    private final Wallet wallet;

    public SendFeedback(Server server, Scheduler scheduler, Messages messages, Styler styler, PluginSettings settings) {
        this.server = Objects.requireNonNull(server, "server");
        this.wallet = BridgedWallet.ofServer(Economies.vault(), System.getLogger("uxmMultiLobby"));
        this.scheduler = Objects.requireNonNull(scheduler, "scheduler");
        this.messages = Objects.requireNonNull(messages, "messages");
        this.styler = Objects.requireNonNull(styler, "styler");
        this.settings = Objects.requireNonNull(settings, "settings");
    }

    public void report(Player player, SendOutcome outcome) {
        Objects.requireNonNull(player, "player");
        Objects.requireNonNull(outcome, "outcome");

        TagResolver[] resolvers = resolvers(player, outcome);
        List<String> lines = settings.current().effects().of(Feedback.of(outcome));
        if (lines.isEmpty()) {
            return;
        }
        ActionContext context = contextFor(player, player, resolvers);
        for (String line : lines) {
            run(line, context);
        }
    }

    private void run(String line, ActionContext context) {
        try {
            ActionList.parse(List.of(line)).run(context);
        } catch (IllegalArgumentException unreadable) {
            server.getLogger()
                    .warning("This line of an effects list cannot be read, so it did nothing: " + line + " ("
                            + unreadable.getMessage() + ")");
        } catch (ActionCostException unaffordable) {
            server.getLogger()
                    .fine("This line of an effects list asked for a cost the player could not pay: " + line + " ("
                            + unaffordable.getMessage() + ")");
        }
    }

    private ActionContext contextFor(Player player, Player reader, TagResolver[] values) {
        return ActionContext.builder(Operands.standard())
                .style(line -> styler.tokens(line, messages.localeOf(reader)))
                .words(path ->
                        MiniMessage.miniMessage().serialize(messages.render(reader, MessageKey.of(path, path), values)))
                .perReader(
                        (each, path) -> MiniMessage.miniMessage()
                                .serialize(messages.render(each, MessageKey.of(path, path), values)),
                        (each, line) -> styler.tokens(line, messages.localeOf(each)))
                .player(player)
                .itemStore(ItemStore.inventory())
                .wallet(wallet)
                .broadcast(server)
                .consoleSink(line -> scheduler.global(() -> server.dispatchCommand(server.getConsoleSender(), line)))
                .barShown((shownTo, shownBar) -> {})
                .playerSink(line -> server.dispatchCommand(player, line))
                .later(takesTheBarDown(player))
                .build();
    }

    private TagResolver[] resolvers(Player player, SendOutcome outcome) {
        List<TagResolver> resolvers = new ArrayList<>();
        switch (outcome) {
            case SendOutcome.Connecting connecting -> resolvers.add(lobby(player, connecting.lobby()));
            case SendOutcome.AlreadyThere alreadyThere -> resolvers.add(lobby(player, alreadyThere.lobby()));
            case SendOutcome.Unreachable unreachable -> resolvers.add(lobby(player, unreachable.lobby()));
            case SendOutcome.NotPermitted notPermitted -> resolvers.add(lobby(player, notPermitted.lobby()));
            case SendOutcome.Full full -> {
                resolvers.add(lobby(player, full.lobby()));
                resolvers.add(Text.placeholder("players", String.valueOf(full.players())));
                resolvers.add(Text.placeholder("maximum", String.valueOf(full.maximum())));
            }
            case SendOutcome.OnCooldown cooldown ->
                resolvers.add(Text.placeholder("seconds", seconds(cooldown.remaining())));
            case SendOutcome.NoSuchLobby noSuchLobby -> resolvers.add(Text.placeholder("name", noSuchLobby.name()));
            case SendOutcome.NothingAvailable ignored -> {}
        }
        return resolvers.toArray(new TagResolver[0]);
    }

    private TagResolver lobby(Player player, Lobby target) {
        Component name =
                messages.render(player, LobbyNames.of(target, styler.theme().smallCaps(messages.localeOf(player))));
        return Text.component("lobby", name);
    }

    static String seconds(Duration remaining) {
        long ceiling = (remaining.toMillis() + 999L) / 1000L;
        return String.valueOf(Math.max(1L, ceiling));
    }

    private BiConsumer<Duration, Runnable> takesTheBarDown(Player subject) {
        return (delay, what) -> scheduler.entityLater(subject, delay, what);
    }
}
