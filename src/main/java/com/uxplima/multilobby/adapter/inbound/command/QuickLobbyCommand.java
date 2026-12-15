package com.uxplima.multilobby.adapter.inbound.command;

import java.util.Objects;

import org.bukkit.entity.Player;

import com.uxplima.multilobby.adapter.inbound.SendFeedback;
import com.uxplima.multilobby.application.SendToBestLobby;
import com.uxplima.uxmlib.command.Sender;
import com.uxplima.uxmlib.command.annotation.annotations.FromConfig;
import com.uxplima.uxmlib.command.annotation.annotations.Permission;
import com.uxplima.uxmlib.command.annotation.annotations.PlayerOnly;
import com.uxplima.uxmlib.command.annotation.annotations.Subcommand;

@FromConfig(
        value = QuickLobbyCommand.KEY,
        fallbackName = "quicklobby",
        description = "Join the lobby with the most room")
@Permission("uxmmultilobby.use")
public final class QuickLobbyCommand {

    public static final String KEY = "quicklobby";

    private final SendToBestLobby sendToBestLobby;
    private final SendFeedback feedback;

    public QuickLobbyCommand(SendToBestLobby sendToBestLobby, SendFeedback feedback) {
        this.sendToBestLobby = Objects.requireNonNull(sendToBestLobby, "sendToBestLobby");
        this.feedback = Objects.requireNonNull(feedback, "feedback");
    }

    @Subcommand("")
    @PlayerOnly
    public void run(Sender sender) {
        Player player = Players.of(sender);
        feedback.report(player, sendToBestLobby.run(player.getUniqueId()));
    }
}
