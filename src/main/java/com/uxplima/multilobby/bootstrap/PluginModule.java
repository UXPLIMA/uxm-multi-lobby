package com.uxplima.multilobby.bootstrap;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Clock;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

import org.bukkit.NamespacedKey;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;

import com.uxplima.multilobby.adapter.inbound.LobbyTool;
import com.uxplima.multilobby.adapter.inbound.LobbyToolView;
import com.uxplima.multilobby.adapter.inbound.SendFeedback;
import com.uxplima.multilobby.adapter.inbound.command.AdminCommand;
import com.uxplima.multilobby.adapter.inbound.command.LanguageSuggestions;
import com.uxplima.multilobby.adapter.inbound.command.LobbyCommand;
import com.uxplima.multilobby.adapter.inbound.command.LobbySuggestions;
import com.uxplima.multilobby.adapter.inbound.command.QuickLobbyCommand;
import com.uxplima.multilobby.adapter.inbound.gui.LobbyMenu;
import com.uxplima.multilobby.adapter.inbound.gui.Windows;
import com.uxplima.multilobby.adapter.inbound.listener.LanguageListener;
import com.uxplima.multilobby.adapter.inbound.listener.LobbyToolListener;
import com.uxplima.multilobby.adapter.outbound.BukkitLobbyPermissions;
import com.uxplima.multilobby.adapter.outbound.BungeeLobbyConnector;
import com.uxplima.multilobby.adapter.outbound.LettuceRedis;
import com.uxplima.multilobby.adapter.outbound.MultiLobbyPlaceholders;
import com.uxplima.multilobby.adapter.outbound.PingStatusSource;
import com.uxplima.multilobby.adapter.outbound.PluginHealth;
import com.uxplima.multilobby.adapter.outbound.PluginSettings;
import com.uxplima.multilobby.adapter.outbound.ProxyStatusSource;
import com.uxplima.multilobby.adapter.outbound.RedisStatusSource;
import com.uxplima.multilobby.adapter.outbound.ScheduledStatusPoller;
import com.uxplima.multilobby.adapter.outbound.ServerListPing;
import com.uxplima.multilobby.application.ListLobbies;
import com.uxplima.multilobby.application.LobbyStatusCache;
import com.uxplima.multilobby.application.LobbyToolPolicy;
import com.uxplima.multilobby.application.SendToBestLobby;
import com.uxplima.multilobby.application.SendToLobby;
import com.uxplima.multilobby.application.message.Keys;
import com.uxplima.multilobby.application.port.LobbyPermissions;
import com.uxplima.multilobby.application.port.LobbyStatusSource;
import com.uxplima.multilobby.domain.LoadBalancer;
import com.uxplima.uxmlib.bedrock.BedrockDetector;
import com.uxplima.uxmlib.bedrock.BedrockScreen;
import com.uxplima.uxmlib.command.annotation.AnnotatedCommands;
import com.uxplima.uxmlib.command.annotation.CommandLine;
import com.uxplima.uxmlib.command.annotation.CommandMessages;
import com.uxplima.uxmlib.command.annotation.ConfiguredCommands;
import com.uxplima.uxmlib.command.annotation.ParamResolvers;
import com.uxplima.uxmlib.command.annotation.annotations.FromConfig;
import com.uxplima.uxmlib.common.Log;
import com.uxplima.uxmlib.common.PlayerCooldowns;
import com.uxplima.uxmlib.config.ClasspathFiles;
import com.uxplima.uxmlib.content.ContentHooks;
import com.uxplima.uxmlib.content.Operands;
import com.uxplima.uxmlib.gui.CatalogueWords;
import com.uxplima.uxmlib.gui.Guis;
import com.uxplima.uxmlib.gui.style.MenuSoundsFile;
import com.uxplima.uxmlib.hook.placeholder.PlaceholderExpansions;
import com.uxplima.uxmlib.hook.placeholder.PlaceholderRegistry;
import com.uxplima.uxmlib.item.HeldItemGuard;
import com.uxplima.uxmlib.menu.MenuBasics;
import com.uxplima.uxmlib.menu.Menus;
import com.uxplima.uxmlib.menu.binding.MenuBindings;
import com.uxplima.uxmlib.menu.binding.MenuPlaceholders;
import com.uxplima.uxmlib.menu.render.ItemRenderer;
import com.uxplima.uxmlib.menu.render.MenuRenderer;
import com.uxplima.uxmlib.menu.runtime.MenuListener;
import com.uxplima.uxmlib.menu.spec.MenuSpec;
import com.uxplima.uxmlib.packet.item.ItemViews;
import com.uxplima.uxmlib.scheduler.PaperScheduler;
import com.uxplima.uxmlib.scheduler.Scheduler;
import com.uxplima.uxmlib.text.language.FilePlayerLanguages;
import com.uxplima.uxmlib.text.language.LanguageChoices;
import com.uxplima.uxmlib.text.language.LanguageFileUpdates;
import com.uxplima.uxmlib.text.language.LanguageResolver;
import com.uxplima.uxmlib.text.language.LanguageServices;
import com.uxplima.uxmlib.text.language.Languages;
import com.uxplima.uxmlib.text.message.LocaleSource;
import com.uxplima.uxmlib.text.message.MessageCatalog;
import com.uxplima.uxmlib.text.message.MessageKey;
import com.uxplima.uxmlib.text.message.Messages;
import com.uxplima.uxmlib.text.style.Styler;
import com.uxplima.uxmlib.text.style.Theme;
import com.uxplima.uxmlib.text.style.ThemeFiles;
import org.jspecify.annotations.Nullable;
import org.spongepowered.configurate.ConfigurateException;

final class PluginModule {

    private static final String THEME_FOLDER = "uxmTheme";

    private boolean placeholdersPublished;

    private static final String MENUS = "menus";

    private static final int MENU_ROWS = 3;

    private static final String MESSAGES = "messages";

    private static final String TOOL_MARKER = "lobby-tool";

    private final JavaPlugin plugin;
    private final PluginSettings settings;

    private @Nullable Styler styler;

    private @Nullable Runnable unpublish;

    private @Nullable Messages messages;

    private @Nullable FilePlayerLanguages store;

    private @Nullable LanguageResolver resolver;

    private @Nullable Languages languages;

    private com.uxplima.uxmlib.scheduler.@Nullable TaskHandle saveTask;

    private static final java.time.Duration SAVE_PERIOD = java.time.Duration.ofMinutes(5L);

    private static final java.time.Duration LANGUAGE_WATCH = java.time.Duration.ofSeconds(1L);

    private @Nullable ItemViews itemViews;

    private @Nullable Menus menus;
    private @Nullable MenuListener menuClicks;
    private @Nullable Windows windows;
    private final LobbyStatusCache statuses;

    private @Nullable ScheduledStatusPoller poller;
    private @Nullable ProxyStatusSource proxySource;

    PluginModule(JavaPlugin plugin) {
        this.plugin = Objects.requireNonNull(plugin, "plugin");
        Path dataFolder = plugin.getDataFolder().toPath();
        extractDefaults(dataFolder);
        this.settings = new PluginSettings(dataFolder.resolve("config.conf"));
        this.statuses = new LobbyStatusCache(Clock.systemUTC());
    }

    void wire() {
        Operands.readingSkills(ContentHooks.skillLevels(plugin.getServer()));
        Path dataFolder = plugin.getDataFolder().toPath();
        Scheduler scheduler = new PaperScheduler(plugin);
        this.languages = readLanguages();
        reportLanguageProblems();

        FilePlayerLanguages chosen =
                FilePlayerLanguages.loadedFrom(plugin.getDataFolder().toPath().resolve("languages.conf"));
        this.store = chosen;

        LanguageResolver languageResolver =
                new LanguageResolver(() -> settings.current().language(), chosen, LanguageServices::registered);
        this.resolver = languageResolver;
        LanguageChoices languageChoices = new LanguageChoices(
                this::foundLocales, languageResolver, settings.current().language());

        Messages messages = buildMessages(languageResolver);
        this.messages = messages;
        settings.afterReload(this::reloadMessages);
        Guis.install(plugin, scheduler);

        openProxyChannels(scheduler);

        LobbyPermissions permissions = new BukkitLobbyPermissions(plugin.getServer());
        PlayerCooldowns cooldowns = PlayerCooldowns.create();
        SendToLobby sendToLobby = new SendToLobby(
                settings, permissions, statuses, cooldowns, new BungeeLobbyConnector(plugin, plugin.getServer()));
        SendToBestLobby sendToBestLobby = new SendToBestLobby(settings, sendToLobby, statuses, new LoadBalancer());
        ListLobbies listLobbies = new ListLobbies(settings, sendToLobby, statuses);
        LobbyToolPolicy toolPolicy = new LobbyToolPolicy(settings, permissions);

        SendFeedback feedback = new SendFeedback(plugin.getServer(), scheduler, messages, styler(), settings);

        MenuBindings bindings = new MenuBindings();
        MenuRenderer renderer = new MenuRenderer(
                new ItemRenderer(
                        new CatalogueWords(messages, styler()), () -> styler().theme(), bindings.placeholders()),
                bindings.conditions());
        Menus engine = Menus.builder(renderer, scheduler, bindings.lists())
                .openRegistries(bindings.actions(), bindings.conditions())
                // pair every open falls through to a chest and a Bedrock player is left with a
                .bedrock(BedrockDetector.forServer(plugin.getServer()), BedrockScreen.forServer(plugin.getServer()))
                .build();
        this.menus = engine;
        MenuBasics.register(bindings, engine);
        MenuPlaceholders.registerPaging(bindings.placeholders());
        MenuSoundsFile menuSounds =
                MenuSoundsFile.read(plugin.getDataFolder().toPath().resolve("config.conf"), "menu.sounds");
        settings.afterReload(menuSounds::reload);
        MenuListener clicks = MenuListener.builder(
                        renderer, bindings.actions(), bindings.conditions(), scheduler, plugin)
                .feedback(menuSounds)
                .build();
        clicks.install();
        this.menuClicks = clicks;
        Windows openWindows = new Windows(engine, messages, dataFolder, Log.of(plugin.getLogger()));
        this.windows = openWindows;

        LobbyMenu menu = new LobbyMenu(
                bindings,
                openWindows,
                messages,
                styler(),
                listLobbies,
                sendToLobby,
                sendToBestLobby,
                feedback,
                () -> settings.current().loadIcons());
        readWindows();
        reportWindows(openWindows, bindings);
        LobbyTool tool = new LobbyTool(new NamespacedKey(plugin, TOOL_MARKER), settings, messages);

        plugin.getServer()
                .getPluginManager()
                .registerEvents(new LobbyToolListener(tool, menu, toolPolicy, settings, cooldowns, scheduler), plugin);
        plugin.getServer()
                .getPluginManager()
                .registerEvents(
                        new HeldItemGuard(item -> settings.current().tool().locked() && tool.isTool(item)), plugin);

        startPolling(scheduler);
        registerCommands(
                dataFolder, scheduler, messages, menu, sendToLobby, sendToBestLobby, listLobbies, languageChoices);
        plugin.getServer().getPluginManager().registerEvents(new LanguageListener(languageResolver), plugin);
        this.saveTask = scheduler.asyncTimer(SAVE_PERIOD, SAVE_PERIOD, handle -> saveChoices());
        ItemViews views = new ItemViews(plugin, scheduler, new LobbyToolView(tool, this::languageOf, viewer -> {
            Player online = plugin.getServer().getPlayer(viewer);
            return online == null ? null : online.getName();
        }));
        views.followLanguage(holder -> messages.localeOf(holder).toLanguageTag(), LANGUAGE_WATCH);
        views.install();
        this.itemViews = views;
        registerPlaceholders();
    }

    private java.util.List<com.uxplima.uxmlib.health.HealthCheck> healthChecks() {
        Windows open = this.windows;
        return java.util.List.of(
                PluginHealth.windows(() -> open == null ? 0 : open.specs().size()),
                PluginHealth.placeholders(() -> placeholdersPublished));
    }

    private void takeThePlaceholdersDown() {
        if (unpublish != null) {
            unpublish.run();
            unpublish = null;
        }
    }

    void shutdown() {
        Operands.forgetEverything();
        takeThePlaceholdersDown();
        if (saveTask != null) {
            saveTask.cancel();
            saveTask = null;
        }
        if (itemViews != null) {
            itemViews.uninstall();
            itemViews = null;
        }
        saveChoices();
        if (menuClicks != null) {
            menuClicks.uninstall();
            menuClicks = null;
        }
        if (menus != null) {
            menus.shutdown();
            menus = null;
        }
        if (poller != null) {
            poller.close();
            poller = null;
        }
        Guis.uninstall();
    }

    private void openProxyChannels(Scheduler scheduler) {
        ProxyStatusSource source = new ProxyStatusSource(plugin, plugin.getServer(), scheduler);
        this.proxySource = source;
        plugin.getServer().getMessenger().registerOutgoingPluginChannel(plugin, BungeeLobbyConnector.CHANNEL);
        plugin.getServer().getMessenger().registerIncomingPluginChannel(plugin, BungeeLobbyConnector.CHANNEL, source);
    }

    private void startPolling(Scheduler scheduler) {
        PluginSettings.Status status = settings.current().status();
        ScheduledStatusPoller started = new ScheduledStatusPoller(
                scheduler,
                () -> settings.current().directory().all(),
                buildSource(status),
                statuses,
                status.interval(),
                plugin.getSLF4JLogger());
        this.poller = started;
        started.start();
        started.refreshNow();
    }

    private void afterReload(Scheduler scheduler) {
        statuses.retainOnly(settings.current().directory().ids());
        if (poller != null) {
            poller.close();
            poller = null;
        }
        startPolling(scheduler);
    }

    private LobbyStatusSource buildSource(PluginSettings.Status status) {
        return switch (status.source()) {
            case PING -> new PingStatusSource(new ServerListPing(), status.timeout());
            case PROXY -> Objects.requireNonNull(proxySource, "proxySource");
            case REDIS -> redisSource(status);
        };
    }

    private LobbyStatusSource redisSource(PluginSettings.Status status) {
        try {
            Class.forName(LettuceRedis.CLIENT_CLASS, false, getClass().getClassLoader());
        } catch (ClassNotFoundException notInstalled) {
            plugin.getSLF4JLogger()
                    .warn(
                            "status.source is redis, but {} is not on the class path. "
                                    + "Install lettuce-core on the server, or choose another source. "
                                    + "Falling back to the proxy source.",
                            LettuceRedis.CLIENT_CLASS);
            return Objects.requireNonNull(proxySource, "proxySource");
        }
        return new RedisStatusSource(
                LettuceRedis.open(
                        status.redisUri(), message -> plugin.getSLF4JLogger().warn(message)),
                status.redisChannel());
    }

    private Optional<Locale> languageOf(UUID viewer) {
        ItemViews views = itemViews;
        return views == null ? Optional.empty() : views.languageOf(viewer).map(Locale::forLanguageTag);
    }

    private void registerPlaceholders() {
        this.unpublish = PlaceholderExpansions.registered(
                        MultiLobbyPlaceholders.IDENTIFIER,
                        new PlaceholderRegistry().fallback(new MultiLobbyPlaceholders(settings, statuses)),
                        "UXPLIMA",
                        plugin.getPluginMeta().getVersion())
                .orElse(null);
        this.placeholdersPublished = unpublish != null;
    }

    private void registerCommands(
            Path dataFolder,
            Scheduler scheduler,
            Messages messages,
            LobbyMenu menu,
            SendToLobby sendToLobby,
            SendToBestLobby sendToBestLobby,
            ListLobbies listLobbies,
            LanguageChoices languageChoices) {
        ConfiguredCommands commands = ConfiguredCommands.load(dataFolder.resolve("commands.conf"));
        ParamResolvers resolvers = ParamResolvers.withDefaults()
                .messages(CommandMessages.fromCatalogue(messages))
                .replacer(FromConfig.class, commands.replacer())
                .suggestions(LanguageSuggestions.KEY, new LanguageSuggestions(languageChoices))
                .suggestions(LobbySuggestions.KEY, new LobbySuggestions(listLobbies));
        SendFeedback feedback = new SendFeedback(plugin.getServer(), scheduler, messages, styler(), settings);

        if (commands.isEnabled(LobbyCommand.KEY, "lobby")) {
            AnnotatedCommands.register(
                    plugin,
                    new LobbyCommand(
                            menu,
                            sendToLobby,
                            feedback,
                            messages,
                            languageChoices,
                            () -> settings.current().language()),
                    resolvers,
                    scheduler);
        }
        if (commands.isEnabled(QuickLobbyCommand.KEY, "quicklobby")) {
            AnnotatedCommands.register(plugin, new QuickLobbyCommand(sendToBestLobby, feedback), resolvers, scheduler);
        }
        if (commands.isEnabled(AdminCommand.KEY, "uxmmultilobby")) {
            AnnotatedCommands.register(
                    plugin,
                    new AdminCommand(
                            settings,
                            messages,
                            plugin.getPluginMeta().getVersion(),
                            () -> afterReload(scheduler),
                            scheduler,
                            this::healthChecks),
                    resolvers,
                    scheduler);
        }
    }

    private Styler styler() {
        if (styler == null) {
            styler = new Styler(loadTheme());
        }
        return styler;
    }

    private Theme loadTheme() {
        Path dataFolder = plugin.getDataFolder().toPath();
        try {
            return ThemeFiles.load(ThemeFiles.shared(dataFolder, THEME_FOLDER), ThemeFiles.own(dataFolder));
        } catch (ConfigurateException | IllegalArgumentException unreadableTheme) {
            plugin.getSLF4JLogger().warn("Cannot read theme.conf. The shipped palette is used.", unreadableTheme);
            return Theme.defaults();
        }
    }

    private Messages buildMessages(LocaleSource locales) {
        return new Messages(loadCatalog(), locales);
    }

    private Locale defaultLocale() {
        return settings.current().language().defaultLocale();
    }

    private void reloadMessages() {
        if (messages == null) {
            return;
        }
        styler().reload(loadTheme());
        this.languages = readLanguages();
        reportLanguageProblems();
        LanguageResolver current = resolver;
        messages.reload(
                loadCatalog(),
                current == null ? LocaleSource.ofDefault(defaultLocale()) : current,
                Map.of(),
                TagResolver.empty());
        readWindows();
    }

    private void readWindows() {
        Windows open = windows;
        if (open != null) {
            open.read(LobbyMenu.MENU, MENU_ROWS);
        }
    }

    private void reportWindows(Windows open, MenuBindings bindings) {
        for (String unanswered : bindings.validate(open.specs())) {
            plugin.getSLF4JLogger().warn("A window file names '{}', and nothing answers it.", unanswered);
        }
        for (MenuSpec spec : open.specs()) {
            for (String button : Windows.overwritten(spec)) {
                plugin.getSLF4JLogger()
                        .warn("'{}' sits in a slot the list is paged through, so a page turn writes over it.", button);
            }
            for (String lobby :
                    LobbyMenu.unplaced(spec, settings.current().directory().all())) {
                plugin.getSLF4JLogger()
                        .warn(
                                "The lobby '{}' asks for a slot the window does not lay its list in, so it takes"
                                        + " the next free one.",
                                lobby);
            }
        }
    }

    private Languages readLanguages() {
        return Languages.load(
                plugin.getDataFolder().toPath().resolve(MESSAGES),
                defaultLocale(),
                getClass().getClassLoader(),
                MESSAGES);
    }

    private void reportLanguageProblems() {
        Languages read = languages;
        if (read == null) {
            return;
        }
        for (String problem : read.problems()) {
            plugin.getSLF4JLogger().warn(problem);
        }
    }

    private MessageCatalog loadCatalog() {
        Languages read = languages;
        if (read == null) {
            read = readLanguages();
            this.languages = read;
        }
        return styler().style(read.catalog(), everyKey(), read.entries(), defaultLocale());
    }

    private java.util.Set<Locale> foundLocales() {
        Languages read = languages;
        return read == null ? java.util.Set.of(defaultLocale()) : read.locales();
    }

    private void saveChoices() {
        FilePlayerLanguages open = store;
        if (open == null || !open.dirty()) {
            return;
        }
        try {
            open.save();
        } catch (RuntimeException unwritable) {
            plugin.getSLF4JLogger().warn("Cannot write the language store.", unwritable);
        }
    }

    private static List<MessageKey> everyKey() {
        List<MessageKey> keys = new ArrayList<>(List.of(Keys.values()));
        keys.addAll(List.of(CommandLine.values()));
        return keys;
    }

    private void mergeShippedConfig(Path dataFolder) {
        Path file = dataFolder.resolve("config.conf");
        if (!Files.isRegularFile(file)) {
            return;
        }
        try {
            if (PluginSettings.bringUpToDate(file, getClass().getClassLoader())) {
                plugin.getSLF4JLogger()
                        .info("config.conf has the keys this release adds. Nothing you wrote changed, and the"
                                + " file as it was is in backups/.");
            }
        } catch (RuntimeException unreadable) {
            plugin.getSLF4JLogger().warn("config.conf could not be brought up to date: {}", unreadable.getMessage());
        }
    }

    private void extractDefaults(Path dataFolder) {
        if (PluginSettings.moveLobbies(dataFolder.resolve("config.conf"))) {
            plugin.getSLF4JLogger().info("Moved the lobby list from config.conf to {}.", PluginSettings.LOBBIES_FILE);
        }
        saveIfAbsent(dataFolder, "config.conf");
        saveIfAbsent(dataFolder, PluginSettings.LOBBIES_FILE);
        mergeShippedConfig(dataFolder);
        saveIfAbsent(dataFolder, "commands.conf");
        saveSharedTheme(dataFolder);
        reportCorrectedLines(
                LanguageFileUpdates.bringUpToDate(getClass().getClassLoader(), MESSAGES, dataFolder.resolve(MESSAGES)));
        for (String window : ClasspathFiles.list(getClass().getClassLoader(), MENUS)) {
            saveIfAbsent(dataFolder, MENUS + "/" + window);
        }
    }

    private void saveSharedTheme(Path dataFolder) {
        Path shared = ThemeFiles.shared(dataFolder, THEME_FOLDER);
        if (Files.isRegularFile(shared)) {
            return;
        }
        try (InputStream shipped = plugin.getResource("theme.conf")) {
            if (shipped == null) {
                return;
            }
            Path folder = shared.getParent();
            if (folder != null) {
                Files.createDirectories(folder);
            }
            Files.copy(shipped, shared);
        } catch (IOException unwritable) {
            plugin.getSLF4JLogger()
                    .warn("Cannot write the theme to {}. The shipped palette is used.", shared, unwritable);
        }
    }

    private void saveIfAbsent(Path dataFolder, String resource) {
        if (Files.isRegularFile(dataFolder.resolve(resource))) {
            return;
        }
        plugin.saveResource(resource, false);
    }

    private void reportCorrectedLines(LanguageFileUpdates.Report report) {
        if (!report.updated().isEmpty()) {
            plugin.getSLF4JLogger()
                    .info(
                            "Corrected {} language lines nobody had changed: {}",
                            report.updated().size(),
                            report.updated());
        }
    }
}
