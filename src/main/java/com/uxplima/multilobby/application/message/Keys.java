package com.uxplima.multilobby.application.message;

import com.uxplima.uxmlib.text.message.MessageKey;

public enum Keys implements MessageKey {
    LANGUAGE_CURRENT("language.current", "<tag:'LOBBY'> <body>You read this in <value><language><body>."),
    LANGUAGE_CHOICES("language.choices", "<tag:'LOBBY'> <body>You may read it in <value><languages><body>."),
    LANGUAGE_CHANGED("language.changed", "<tag:'LOBBY'> <body>You now read this in <value><language><body>."),
    LANGUAGE_ALREADY("language.already", "<tag:'LOBBY'> <body>You already read this in <value><language><body>."),
    LANGUAGE_RESET("language.reset", "<tag:'LOBBY'> <body>You no longer have a language of your own."),
    LANGUAGE_SEPARATOR("language.separator", "<dim>, "),
    LANGUAGE_UNKNOWN(
            "language.unknown",
            "<etag:'ERROR'> <body>This server has no <value><input><body>. It has <value><languages><body>."),
    LANGUAGE_FORCED(
            "language.forced",
            "<etag:'ERROR'> <body>This server reads one language, and it is <value><language><body>."),
    LANGUAGE_SET_PLAYER(
            "language.set-player", "<tag:'LOBBY'> <value><player><body> now reads <value><language><body>."),
    LANGUAGE_SET_PLAYER_AWAY(
            "language.set-player-away",
            "<tag:'LOBBY'> <value><player><body> is away and reads <value><language><body> from their next join."),
    LANGUAGE_RESET_PLAYER(
            "language.reset-player", "<tag:'LOBBY'> <value><player><body> no longer has a language of their own."),
    LANGUAGE_RESET_PLAYER_AWAY(
            "language.reset-player-away",
            "<tag:'LOBBY'> <value><player><body> is away, and their language is cleared at their next join."),
    LANGUAGE_FORCED_ANYWAY(
            "language.forced-anyway",
            "<tag:'LOBBY'> <body>It is kept, and everyone reads <value><language><body> while that is forced."),
    LANGUAGE_UNKNOWN_PLAYER(
            "language.unknown-player", "<etag:'ERROR'> <body>Nobody called <value><input><body> has played here."),

    USAGE("admin.usage", "<tag:'LOBBY'> <body>Add <value>help<body> after this command to see everything it does."),
    VERSION("admin.version", "<tag:'LOBBY'> <body>uxmMultiLobby <value><version>"),
    RELOADED("admin.reloaded", "<tag:'LOBBY'> <body>The configuration is loaded again, in <value><ms><body> ms."),
    RELOAD_FAILED("admin.reload-failed", "<etag:'ERROR'> <body>The reload failed. The console holds the reason."),

    CONNECTING_CHAT("connecting.chat", "<tag:'LOBBY'> <body>You are on your way to <value><lobby><body>."),
    CONNECTING_TITLE("connecting.title", "<accent><lobby>"),
    CONNECTING_SUBTITLE("connecting.subtitle", "<subtext>Hold on."),
    CONNECTING_ACTION_BAR("connecting.action-bar", "<body>You are on your way to <value><lobby><body>."),

    ALREADY_THERE_CHAT("already-there.chat", "<tag:'LOBBY'> <body>You are on <value><lobby><body> already."),
    ALREADY_THERE_TITLE("already-there.title", "<accent><lobby>"),
    ALREADY_THERE_SUBTITLE("already-there.subtitle", "<subtext>You are here already."),
    ALREADY_THERE_ACTION_BAR("already-there.action-bar", "<body>You are on <value><lobby><body> already."),

    UNREACHABLE_CHAT("unreachable.chat", "<etag:'ERROR'> <body><value><lobby><body> is not answering."),
    UNREACHABLE_TITLE("unreachable.title", "<bad><lobby>"),
    UNREACHABLE_SUBTITLE("unreachable.subtitle", "<subtext>That lobby is down."),
    UNREACHABLE_ACTION_BAR("unreachable.action-bar", "<bad><lobby><body> is not answering."),

    FULL_CHAT(
            "full.chat",
            "<etag:'ERROR'> <body><value><lobby><body> is full, with <value><players><body> of <value><maximum><body>."),
    FULL_TITLE("full.title", "<bad><lobby>"),
    FULL_SUBTITLE("full.subtitle", "<subtext>That lobby is full."),
    FULL_ACTION_BAR("full.action-bar", "<bad><lobby><body> is full."),

    NOT_PERMITTED_CHAT("not-permitted.chat", "<etag:'ERROR'> <body>You may not join <value><lobby><body>."),
    NOT_PERMITTED_TITLE("not-permitted.title", "<bad><lobby>"),
    NOT_PERMITTED_SUBTITLE("not-permitted.subtitle", "<subtext>You may not join that lobby."),
    NOT_PERMITTED_ACTION_BAR("not-permitted.action-bar", "<body>You may not join <value><lobby><body>."),

    COOLDOWN_CHAT("cooldown.chat", "<etag:'ERROR'> <body>Wait <value><seconds><body> seconds before you move again."),
    COOLDOWN_TITLE("cooldown.title", "<bad><seconds>"),
    COOLDOWN_SUBTITLE("cooldown.subtitle", "<subtext>Wait a moment."),
    COOLDOWN_ACTION_BAR("cooldown.action-bar", "<body>Wait <value><seconds><body> seconds."),

    NO_SUCH_LOBBY_CHAT("no-such-lobby.chat", "<etag:'ERROR'> <body>There is no lobby named <value><name><body>."),
    NO_SUCH_LOBBY_TITLE("no-such-lobby.title", "<bad><name>"),
    NO_SUCH_LOBBY_SUBTITLE("no-such-lobby.subtitle", "<subtext>No lobby has that name."),
    NO_SUCH_LOBBY_ACTION_BAR("no-such-lobby.action-bar", "<body>There is no lobby named <value><name><body>."),

    NOTHING_AVAILABLE_CHAT("nothing-available.chat", "<etag:'ERROR'> <body>No lobby has room for you right now."),
    NOTHING_AVAILABLE_TITLE("nothing-available.title", "<bad>No lobby"),
    NOTHING_AVAILABLE_SUBTITLE("nothing-available.subtitle", "<subtext>Try again in a moment."),
    NOTHING_AVAILABLE_ACTION_BAR("nothing-available.action-bar", "<body>No lobby has room for you."),

    MENU_TITLE("menu.title", "Lobbies"),
    MENU_MISSING("menu.missing", "<etag:'ERROR'> <body>The window <value><menu><body> has no file."),
    MENU_LORE_DESCRIPTION("menu.lore.description", "Description"),
    MENU_LORE_DETAILS("menu.lore.details", "Details"),
    MENU_BUTTON_PREVIOUS("menu.button.previous", "<accent>← Previous page"),
    MENU_BUTTON_NEXT("menu.button.next", "<accent>→ Next page"),

    MENU_LOBBY_TITLE("menu.lobby.title", "<lobby>"),
    MENU_LOBBY_CRUMB("menu.lobby.crumb", "Lobby"),
    MENU_LOBBY_DESCRIPTION("menu.lobby.description", "One lobby of this network.\nEvery lobby holds the same build."),
    MENU_LOBBY_PLAYERS_LABEL("menu.lobby.players.label", "Players"),
    MENU_LOBBY_PLAYERS_VALUE("menu.lobby.players.value", "<value><players><subtext> of <value><maximum>"),
    MENU_LOBBY_ONLINE_LABEL("menu.lobby.online.label", "Status"),
    MENU_LOBBY_ONLINE_VALUE("menu.lobby.online.value", "<good>Online"),
    MENU_LOBBY_FULL_LABEL("menu.lobby.full.label", "Status"),
    MENU_LOBBY_FULL_VALUE("menu.lobby.full.value", "<bad>Full"),
    MENU_LOBBY_OFFLINE_LABEL("menu.lobby.offline.label", "Status"),
    MENU_LOBBY_OFFLINE_VALUE("menu.lobby.offline.value", "<dim>Offline"),
    MENU_LOBBY_UNKNOWN_LABEL("menu.lobby.unknown.label", "Status"),
    MENU_LOBBY_UNKNOWN_VALUE("menu.lobby.unknown.value", "<muted>Checking"),

    MENU_ACTION_JOIN("menu.action.join", "<cta>Click<subtext> to join it"),
    MENU_ACTION_CURRENT("menu.action.current", "<good>You are here"),
    MENU_ACTION_LOCKED("menu.action.locked", "<bad>You may not join this lobby"),
    MENU_ACTION_FULL("menu.action.full", "<bad>This lobby is full"),
    MENU_ACTION_OFFLINE("menu.action.offline", "<dim>This lobby is not answering"),
    MENU_ACTION_UNKNOWN("menu.action.unknown", "<muted>Waiting for the first answer"),

    MENU_BEST_TITLE("menu.best.title", "Send me anywhere"),
    MENU_BEST_CRUMB("menu.best.crumb", "Lobby"),
    MENU_BEST_DESCRIPTION("menu.best.description", "The lobby with the most room.\nThe plugin picks it for you."),
    MENU_BEST_ACTION("menu.best.action", "<cta>Click<subtext> to go there"),

    TOOL_NAME("tool.name", "<h:'Lobbies':6>"),
    TOOL_LORE("tool.lore", "<cta>Right click<subtext> to choose a lobby"),

    LOBBY_LOBBY_1_NAME("lobby.lobby-1.name", "Lobby One"),
    LOBBY_LOBBY_2_NAME("lobby.lobby-2.name", "Lobby Two"),
    LOBBY_LOBBY_PRIVATE_NAME("lobby.lobby-private.name", "Private Lobby"),

    DOCTOR_HEADER("admin.doctor.header", "<h:'How this plugin is'>"),
    DOCTOR_OK("admin.doctor.ok", "<good>ok<body>  <value><check><body>: <subtext><said>"),
    DOCTOR_WARN("admin.doctor.warn", "<warn>warn<body>  <value><check><body>: <subtext><said>"),
    DOCTOR_FAIL("admin.doctor.fail", "<bad>fail<body>  <value><check><body>: <subtext><said>"),
    DOCTOR_WELL("admin.doctor.well", "<tag:'LOBBY'> <body>Everything answered."),
    DOCTOR_UNWELL(
            "admin.doctor.unwell",
            "<etag:'ERROR'> <body>Something is wrong above. The console carries the whole of it."),
    DOCTOR_CHECK_WINDOWS("admin.doctor.check.windows", "menus"),
    DOCTOR_CHECK_PLACEHOLDERS("admin.doctor.check.placeholders", "placeholders"),
    DOCTOR_WINDOWS_NONE("admin.doctor.windows.none", "no menu file was read, so no menu can open"),
    DOCTOR_WINDOWS_READ("admin.doctor.windows.read", "<count> read"),
    DOCTOR_PLACEHOLDERS_PUBLISHED("admin.doctor.placeholders.published", "published"),
    DOCTOR_PLACEHOLDERS_ABSENT(
            "admin.doctor.placeholders.absent",
            "PlaceholderAPI is not on this server, so our placeholders show nothing; the rest works");
    public static final String DOCTOR_CHECKS = "admin.doctor.check";

    private final String path;
    private final String defaultTemplate;

    Keys(String path, String defaultTemplate) {
        this.path = path;
        this.defaultTemplate = defaultTemplate;
    }

    @Override
    public String path() {
        return path;
    }

    @Override
    public String defaultTemplate() {
        return defaultTemplate;
    }
}
