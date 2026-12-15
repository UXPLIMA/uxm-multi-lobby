package com.uxplima.multilobby.adapter.outbound;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;

import com.uxplima.multilobby.application.message.Feedback;
import com.uxplima.multilobby.application.port.LobbyConfiguration;
import com.uxplima.multilobby.domain.Lobby;
import com.uxplima.multilobby.domain.LobbyDirectory;
import com.uxplima.multilobby.domain.LobbyId;
import com.uxplima.multilobby.domain.LobbyLoad;
import com.uxplima.multilobby.domain.WorldFilter;
import com.uxplima.uxmlib.config.HoconConfig;
import com.uxplima.uxmlib.text.language.LanguageSettings;
import org.jspecify.annotations.Nullable;

public final class PluginSettings implements LobbyConfiguration {

    public enum SourceKind {
        PROXY,
        PING,
        REDIS
    }

    private static final String[] OPERATOR_LISTS = {"lobbies"};

    public static final String LOBBIES_FILE = "lobbies.conf";

    public static boolean moveLobbies(Path configFile) {
        Objects.requireNonNull(configFile, "configFile");
        Path lobbies = configFile.resolveSibling(LOBBIES_FILE);
        if (!Files.isRegularFile(configFile) || Files.exists(lobbies)) {
            return false;
        }
        try {
            List<String> lines = new ArrayList<>(Files.readAllLines(configFile, StandardCharsets.UTF_8));
            int start = -1;
            for (int index = 0; index < lines.size(); index++) {
                if (lines.get(index).matches("lobbies\\s*=?\\s*\\{\\s*")) {
                    start = index;
                    break;
                }
            }
            if (start < 0) {
                return false;
            }
            int end = start + 1;
            while (end < lines.size() && !lines.get(end).equals("}")) {
                end++;
            }
            if (end == lines.size()) {
                return false;
            }
            int head = start;
            while (head > 0 && lines.get(head - 1).startsWith("#")) {
                head--;
            }
            List<String> moved = new ArrayList<>(lines.subList(head, end + 1));
            lines.subList(head, end + 1).clear();
            Files.write(lobbies, moved, StandardCharsets.UTF_8);
            Files.write(configFile, lines, StandardCharsets.UTF_8);
            return true;
        } catch (IOException failed) {
            throw new UncheckedIOException("cannot move the lobbies of " + configFile, failed);
        }
    }

    public static boolean bringUpToDate(Path file, ClassLoader resources) {
        Objects.requireNonNull(file, "file");
        Objects.requireNonNull(resources, "resources");
        if (!Files.isRegularFile(file)) {
            return false;
        }
        return HoconConfig.load(file).mergeDefaults("config.conf", resources, OPERATOR_LISTS);
    }

    public record Status(
            SourceKind source,
            Duration interval,
            Duration timeout,
            Duration staleAfter,
            String redisUri,
            String redisChannel) {

        public Status {
            Objects.requireNonNull(source, "source");
            Objects.requireNonNull(redisUri, "redisUri");
            Objects.requireNonNull(redisChannel, "redisChannel");
            requirePositive("status.interval-ms", interval);
            requirePositive("status.timeout-ms", timeout);
            Objects.requireNonNull(staleAfter, "staleAfter");
            if (staleAfter.isNegative()) {
                throw new IllegalArgumentException("status.stale-after-ms must not be negative, got: " + staleAfter);
            }
            if (source == SourceKind.REDIS && redisChannel.isBlank()) {
                throw new IllegalArgumentException("status.redis.channel must be set when the source is redis");
            }
        }
    }

    public record Channels(boolean chat, boolean title, boolean actionBar, String sound, float volume, float pitch) {

        public Channels {
            Objects.requireNonNull(sound, "sound");
            if (volume < 0.0f) {
                throw new IllegalArgumentException("a feedback volume must not be negative, got: " + volume);
            }
            if (pitch < 0.5f || pitch > 2.0f) {
                throw new IllegalArgumentException("a feedback pitch must be within 0.5 to 2.0, got: " + pitch);
            }
        }

        public boolean hasSound() {
            return !sound.isBlank();
        }
    }

    public record FeedbackSettings(
            Map<Feedback, Channels> byOutcome, Duration fadeIn, Duration stay, Duration fadeOut) {

        public FeedbackSettings {
            Objects.requireNonNull(byOutcome, "byOutcome");
            Objects.requireNonNull(fadeIn, "fadeIn");
            Objects.requireNonNull(stay, "stay");
            Objects.requireNonNull(fadeOut, "fadeOut");
            byOutcome = Map.copyOf(byOutcome);
            for (Feedback outcome : Feedback.values()) {
                if (!byOutcome.containsKey(outcome)) {
                    throw new IllegalArgumentException("feedback." + outcome.configPath() + " is missing");
                }
            }
        }

        public Channels of(Feedback outcome) {
            Channels channels = byOutcome.get(outcome);
            if (channels == null) {
                throw new IllegalStateException("no feedback for " + outcome);
            }
            return channels;
        }
    }

    public record Tool(
            boolean enabled,
            String material,
            int slot,
            boolean locked,
            boolean giveOnJoin,
            boolean giveOnWorldChange,
            Optional<String> permission,
            WorldFilter worlds) {

        public Tool {
            Objects.requireNonNull(material, "material");
            Objects.requireNonNull(permission, "permission");
            Objects.requireNonNull(worlds, "worlds");
            if (slot < 0 || slot > 8) {
                throw new IllegalArgumentException("tool.slot must be a hotbar slot, 0 to 8, got: " + slot);
            }
            if (material.isBlank()) {
                throw new IllegalArgumentException("tool.material must not be blank");
            }
        }
    }

    public record Effects(Map<Feedback, List<String>> byOutcome) {

        public Effects {
            Objects.requireNonNull(byOutcome, "byOutcome");
            Map<Feedback, List<String>> copied = new EnumMap<>(Feedback.class);
            byOutcome.forEach((outcome, lines) -> copied.put(outcome, List.copyOf(lines)));
            for (Feedback outcome : Feedback.values()) {
                if (!copied.containsKey(outcome)) {
                    throw new IllegalArgumentException("no list was read for " + outcome.configPath());
                }
            }
            byOutcome = Collections.unmodifiableMap(copied);
        }

        public List<String> of(Feedback outcome) {
            Objects.requireNonNull(outcome, "outcome");
            return Objects.requireNonNull(byOutcome.get(outcome), outcome::configPath);
        }
    }

    public record LoadIcons(int busyAtPercent, Map<LobbyLoad, String> icons) {

        public LoadIcons {
            LobbyLoad.requireBusyMark(busyAtPercent);
            Objects.requireNonNull(icons, "icons");
            icons = Collections.unmodifiableMap(new EnumMap<>(icons));
            for (LobbyLoad load : LobbyLoad.values()) {
                String icon = icons.get(load);
                if (icon == null || icon.isBlank()) {
                    throw new IllegalArgumentException("menu.load-icons." + load.word() + " must name a material");
                }
            }
        }

        public String of(LobbyLoad load) {
            return Objects.requireNonNull(icons.get(Objects.requireNonNull(load, "load")), load::word);
        }
    }

    public record Snapshot(
            LanguageSettings language,
            Optional<LobbyId> currentLobby,
            LobbyDirectory directory,
            Status status,
            Duration cooldown,
            boolean hideLocked,
            LoadIcons loadIcons,
            Tool tool,
            FeedbackSettings feedback,
            Effects effects) {

        public Snapshot {
            Objects.requireNonNull(language, "language");
            Objects.requireNonNull(currentLobby, "currentLobby");
            Objects.requireNonNull(directory, "directory");
            Objects.requireNonNull(status, "status");
            Objects.requireNonNull(cooldown, "cooldown");
            Objects.requireNonNull(loadIcons, "loadIcons");
            Objects.requireNonNull(tool, "tool");
            Objects.requireNonNull(feedback, "feedback");
            Objects.requireNonNull(effects, "effects");
            if (cooldown.isNegative()) {
                throw new IllegalArgumentException("connect.cooldown-ms must not be negative, got: " + cooldown);
            }
            currentLobby.ifPresent(id -> {
                if (directory.find(id).isEmpty()) {
                    throw new IllegalArgumentException("this-lobby names " + id + ", which is not in the lobbies list");
                }
            });
        }
    }

    private final Path file;

    private volatile Snapshot current;

    public PluginSettings(Path file) {
        this.file = Objects.requireNonNull(file, "file");
        this.current = read();
    }

    public Snapshot current() {
        return current;
    }

    private final List<Runnable> afterReload = new ArrayList<>();

    public void afterReload(Runnable action) {
        afterReload.add(Objects.requireNonNull(action, "action"));
    }

    public void reload() {
        this.current = read();
        for (Runnable action : afterReload) {
            action.run();
        }
    }

    @Override
    public LobbyDirectory directory() {
        return current.directory();
    }

    @Override
    public Optional<LobbyId> currentLobby() {
        return current.currentLobby();
    }

    @Override
    public Duration cooldown() {
        return current.cooldown();
    }

    @Override
    public Duration staleAfter() {
        return current.status().staleAfter();
    }

    @Override
    public boolean hideLockedLobbies() {
        return current.hideLocked();
    }

    @Override
    public boolean toolEnabled() {
        return current.tool().enabled();
    }

    @Override
    public WorldFilter toolWorlds() {
        return current.tool().worlds();
    }

    @Override
    public Optional<String> toolPermission() {
        return current.tool().permission();
    }

    private Snapshot read() {
        HoconConfig config = HoconConfig.load(file);
        Path lobbiesFile = file.resolveSibling(LOBBIES_FILE);
        HoconConfig lobbies = Files.isRegularFile(lobbiesFile) ? HoconConfig.load(lobbiesFile) : config;
        return new Snapshot(
                language(config),
                optionalId(config.getString("this-lobby", "")),
                readLobbies(lobbies),
                readStatus(config),
                Duration.ofMillis(config.getLong("connect.cooldown-ms", 3000L)),
                config.getBoolean("menu.hide-locked", false),
                readLoadIcons(config),
                readTool(config),
                readFeedback(config),
                readEffects(config));
    }

    private static Optional<LobbyId> optionalId(String raw) {
        String trimmed = raw.trim();
        return trimmed.isEmpty() ? Optional.empty() : Optional.of(new LobbyId(trimmed.toLowerCase(Locale.ROOT)));
    }

    private static Optional<String> optionalText(String raw) {
        String trimmed = raw.trim();
        return trimmed.isEmpty() ? Optional.empty() : Optional.of(trimmed);
    }

    private LobbyDirectory readLobbies(HoconConfig config) {
        List<Lobby> lobbies = new ArrayList<>();
        int fallbackSlot = 10;
        for (String rawId : config.keys("lobbies")) {
            String base = "lobbies." + rawId + ".";
            LobbyId id = new LobbyId(rawId.trim().toLowerCase(Locale.ROOT));
            lobbies.add(new Lobby(
                    id,
                    config.getString(base + "fallback-name", rawId),
                    config.getString(base + "proxy-name", rawId),
                    config.getString(base + "host", "127.0.0.1"),
                    config.getInt(base + "port", 25565),
                    config.getInt(base + "maximum", 100),
                    config.getInt(base + "slot", fallbackSlot),
                    config.getString(base + "icon", "GRASS_BLOCK"),
                    optionalText(config.getString(base + "permission", "")),
                    config.getDouble(base + "weight", 1.0d)));
            fallbackSlot++;
        }
        return new LobbyDirectory(lobbies);
    }

    private static final Map<LobbyLoad, String> SHIPPED_LOAD_ICONS = Map.of(
            LobbyLoad.CURRENT, "BLUE_CANDLE",
            LobbyLoad.OPEN, "LIME_CANDLE",
            LobbyLoad.BUSY, "YELLOW_CANDLE",
            LobbyLoad.FULL, "RED_CANDLE",
            LobbyLoad.CLOSED, "GRAY_CANDLE");

    private static LoadIcons readLoadIcons(HoconConfig config) {
        Map<LobbyLoad, String> icons = new EnumMap<>(LobbyLoad.class);
        for (LobbyLoad load : LobbyLoad.values()) {
            icons.put(
                    load,
                    config.getString(
                                    "menu.load-icons." + load.word(),
                                    Objects.requireNonNull(SHIPPED_LOAD_ICONS.get(load), load::word))
                            .trim());
        }
        return new LoadIcons(config.getInt("menu.busy-at-percent", 50), icons);
    }

    private Status readStatus(HoconConfig config) {
        return new Status(
                sourceKind(config.getString("status.source", "proxy")),
                Duration.ofMillis(config.getLong("status.interval-ms", 5000L)),
                Duration.ofMillis(config.getLong("status.timeout-ms", 1500L)),
                Duration.ofMillis(config.getLong("status.stale-after-ms", 15000L)),
                config.getString("status.redis.uri", ""),
                config.getString("status.redis.channel", "uxm:multilobby:status"));
    }

    private static SourceKind sourceKind(String raw) {
        String wanted = raw.trim().toUpperCase(Locale.ROOT);
        for (SourceKind kind : SourceKind.values()) {
            if (kind.name().equals(wanted)) {
                return kind;
            }
        }
        throw new IllegalArgumentException("status.source must be proxy, ping or redis, got: " + raw);
    }

    private Tool readTool(HoconConfig config) {
        return new Tool(
                config.getBoolean("tool.enabled", true),
                config.getString("tool.material", "COMPASS"),
                config.getInt("tool.slot", 4),
                config.getBoolean("tool.locked", true),
                config.getBoolean("tool.give-on-join", true),
                config.getBoolean("tool.give-on-world-change", true),
                optionalText(config.getString("tool.permission", "")),
                readWorlds(config));
    }

    private WorldFilter readWorlds(HoconConfig config) {
        String raw = config.getString("tool.worlds.mode", "everywhere").trim().toUpperCase(Locale.ROOT);
        WorldFilter.Mode mode;
        try {
            mode = WorldFilter.Mode.valueOf(raw);
        } catch (IllegalArgumentException unknownMode) {
            throw new IllegalArgumentException(
                    "tool.worlds.mode must be everywhere, only or except, got: "
                            + config.getString("tool.worlds.mode", ""),
                    unknownMode);
        }
        return new WorldFilter(mode, Set.copyOf(config.getList("tool.worlds.list", String.class)));
    }

    private static final Map<Feedback, List<String>> SHIPPED_EFFECTS = shippedEffects();

    private static Map<Feedback, List<String>> shippedEffects() {
        Map<Feedback, List<String>> shipped = new EnumMap<>(Feedback.class);
        String refused = "[sound] block.note_block.bass 0.6 0.6";
        shipped.put(
                Feedback.CONNECTING,
                List.of(
                        "[message] @connecting.chat",
                        "[actionbar] @connecting.action-bar",
                        "[sound] entity.enderman.teleport 0.6 1.2"));
        shipped.put(
                Feedback.ALREADY_THERE,
                List.of("[message] @already-there.chat", "[sound] block.note_block.bass 0.6 0.8"));
        shipped.put(Feedback.UNREACHABLE, List.of("[message] @unreachable.chat", refused));
        shipped.put(Feedback.FULL, List.of("[message] @full.chat", refused));
        shipped.put(Feedback.NOT_PERMITTED, List.of("[message] @not-permitted.chat", refused));
        shipped.put(
                Feedback.COOLDOWN, List.of("[actionbar] @cooldown.action-bar", "[sound] block.note_block.hat 0.5 1.4"));
        shipped.put(Feedback.NO_SUCH_LOBBY, List.of("[message] @no-such-lobby.chat"));
        shipped.put(Feedback.NOTHING_AVAILABLE, List.of("[message] @nothing-available.chat", refused));
        return Collections.unmodifiableMap(shipped);
    }

    private Effects readEffects(HoconConfig config) {
        Map<Feedback, List<String>> read = new EnumMap<>(Feedback.class);
        for (Feedback outcome : Feedback.values()) {
            if (!config.nodeAt("effects", outcome.configPath()).virtual()) {
                read.put(outcome, List.copyOf(config.getList("effects." + outcome.configPath(), String.class)));
            } else if (!config.nodeAt("feedback", outcome.configPath()).virtual()) {
                read.put(outcome, foldedChannels(config, outcome));
            } else {
                read.put(outcome, SHIPPED_EFFECTS.get(outcome));
            }
        }
        return new Effects(read);
    }

    private static List<String> foldedChannels(HoconConfig config, Feedback outcome) {
        String at = "feedback." + outcome.configPath() + ".";
        List<String> lines = new ArrayList<>();
        if (config.getBoolean(at + "chat", true)) {
            lines.add("[message] @" + outcome.chat().path());
        }
        if (config.getBoolean(at + "action-bar", false)) {
            lines.add("[actionbar] @" + outcome.actionBar().path());
        }
        if (config.getBoolean(at + "title", false)) {
            lines.add("[subtitle] @%s | @%s %s %s %s"
                    .formatted(
                            outcome.title().path(),
                            outcome.subtitle().path(),
                            seconds(config, "feedback.title.fade-in-ms", 250L),
                            seconds(config, "feedback.title.stay-ms", 1500L),
                            seconds(config, "feedback.title.fade-out-ms", 250L)));
        }
        String sound = config.getString(at + "sound", "").trim();
        if (!sound.isBlank()) {
            lines.add("[sound] %s %s %s"
                    .formatted(sound, config.getDouble(at + "volume", 1.0d), config.getDouble(at + "pitch", 1.0d)));
        }
        return List.copyOf(lines);
    }

    private static String seconds(HoconConfig config, String path, long fallback) {
        return String.valueOf(config.getLong(path, fallback) / 1000.0d);
    }

    private FeedbackSettings readFeedback(HoconConfig config) {
        Map<Feedback, Channels> byOutcome = new EnumMap<>(Feedback.class);
        for (Feedback outcome : Feedback.values()) {
            String base = "feedback." + outcome.configPath() + ".";
            byOutcome.put(
                    outcome,
                    new Channels(
                            config.getBoolean(base + "chat", true),
                            config.getBoolean(base + "title", false),
                            config.getBoolean(base + "action-bar", false),
                            config.getString(base + "sound", ""),
                            (float) config.getDouble(base + "volume", 1.0d),
                            (float) config.getDouble(base + "pitch", 1.0d)));
        }
        return new FeedbackSettings(
                byOutcome,
                Duration.ofMillis(config.getLong("feedback.title.fade-in-ms", 250L)),
                Duration.ofMillis(config.getLong("feedback.title.stay-ms", 1500L)),
                Duration.ofMillis(config.getLong("feedback.title.fade-out-ms", 250L)));
    }

    private static void requirePositive(String path, Duration value) {
        Objects.requireNonNull(value, path);
        if (value.isZero() || value.isNegative()) {
            throw new IllegalArgumentException(path + " must be positive, got: " + value);
        }
    }

    private static LanguageSettings language(HoconConfig config) {
        return new LanguageSettings(
                localeOf(config.getString("language.default", "en"), Locale.ENGLISH),
                config.getBoolean("language.follow-client", true),
                forcedLocale(config.getString("language.force", "")));
    }

    private static @Nullable Locale forcedLocale(String tag) {
        return tag.isBlank() ? null : localeOf(tag, Locale.ENGLISH);
    }

    private static Locale localeOf(String tag, Locale fallback) {
        Locale locale = Locale.forLanguageTag(tag.trim().replace('_', '-'));
        return locale.getLanguage().isEmpty() ? fallback : locale;
    }
}
