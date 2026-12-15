package com.uxplima.multilobby.application.message;

import com.uxplima.multilobby.application.SendOutcome;

public enum Feedback {
    CONNECTING(
            "connecting",
            Keys.CONNECTING_CHAT,
            Keys.CONNECTING_TITLE,
            Keys.CONNECTING_SUBTITLE,
            Keys.CONNECTING_ACTION_BAR),
    ALREADY_THERE(
            "already-there",
            Keys.ALREADY_THERE_CHAT,
            Keys.ALREADY_THERE_TITLE,
            Keys.ALREADY_THERE_SUBTITLE,
            Keys.ALREADY_THERE_ACTION_BAR),
    UNREACHABLE(
            "unreachable",
            Keys.UNREACHABLE_CHAT,
            Keys.UNREACHABLE_TITLE,
            Keys.UNREACHABLE_SUBTITLE,
            Keys.UNREACHABLE_ACTION_BAR),
    FULL("full", Keys.FULL_CHAT, Keys.FULL_TITLE, Keys.FULL_SUBTITLE, Keys.FULL_ACTION_BAR),
    NOT_PERMITTED(
            "not-permitted",
            Keys.NOT_PERMITTED_CHAT,
            Keys.NOT_PERMITTED_TITLE,
            Keys.NOT_PERMITTED_SUBTITLE,
            Keys.NOT_PERMITTED_ACTION_BAR),
    COOLDOWN("cooldown", Keys.COOLDOWN_CHAT, Keys.COOLDOWN_TITLE, Keys.COOLDOWN_SUBTITLE, Keys.COOLDOWN_ACTION_BAR),
    NO_SUCH_LOBBY(
            "no-such-lobby",
            Keys.NO_SUCH_LOBBY_CHAT,
            Keys.NO_SUCH_LOBBY_TITLE,
            Keys.NO_SUCH_LOBBY_SUBTITLE,
            Keys.NO_SUCH_LOBBY_ACTION_BAR),
    NOTHING_AVAILABLE(
            "nothing-available",
            Keys.NOTHING_AVAILABLE_CHAT,
            Keys.NOTHING_AVAILABLE_TITLE,
            Keys.NOTHING_AVAILABLE_SUBTITLE,
            Keys.NOTHING_AVAILABLE_ACTION_BAR);

    private final String configPath;
    private final Keys chat;
    private final Keys title;
    private final Keys subtitle;
    private final Keys actionBar;

    Feedback(String configPath, Keys chat, Keys title, Keys subtitle, Keys actionBar) {
        this.configPath = configPath;
        this.chat = chat;
        this.title = title;
        this.subtitle = subtitle;
        this.actionBar = actionBar;
    }

    public static Feedback of(SendOutcome outcome) {
        return switch (outcome) {
            case SendOutcome.Connecting ignored -> CONNECTING;
            case SendOutcome.AlreadyThere ignored -> ALREADY_THERE;
            case SendOutcome.Unreachable ignored -> UNREACHABLE;
            case SendOutcome.Full ignored -> FULL;
            case SendOutcome.NotPermitted ignored -> NOT_PERMITTED;
            case SendOutcome.OnCooldown ignored -> COOLDOWN;
            case SendOutcome.NoSuchLobby ignored -> NO_SUCH_LOBBY;
            case SendOutcome.NothingAvailable ignored -> NOTHING_AVAILABLE;
        };
    }

    public String configPath() {
        return configPath;
    }

    public Keys chat() {
        return chat;
    }

    public Keys title() {
        return title;
    }

    public Keys subtitle() {
        return subtitle;
    }

    public Keys actionBar() {
        return actionBar;
    }
}
