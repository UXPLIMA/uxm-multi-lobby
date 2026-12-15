package com.uxplima.multilobby.adapter.outbound;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;

import com.uxplima.multilobby.application.port.LobbyStatusSource;
import com.uxplima.multilobby.domain.Lobby;
import com.uxplima.multilobby.domain.LobbyId;
import com.uxplima.multilobby.domain.LobbyStatus;
import com.uxplima.uxmlib.redis.RedisBus;
import org.jspecify.annotations.Nullable;

public final class RedisStatusSource implements LobbyStatusSource {

    private static final String SEPARATOR = ";";
    private static final int FIELDS = 3;

    private final RedisBus bus;
    private final String channel;
    private final Map<LobbyId, Integer> configuredMaximum = new ConcurrentHashMap<>();
    private volatile @Nullable Sink sink;
    private volatile boolean subscribed;

    public RedisStatusSource(RedisBus bus, String channel) {
        this.bus = Objects.requireNonNull(bus, "bus");
        this.channel = Objects.requireNonNull(channel, "channel");
    }

    @Override
    public void refresh(List<Lobby> lobbies, Sink target) {
        Objects.requireNonNull(lobbies, "lobbies");
        this.sink = Objects.requireNonNull(target, "target");

        configuredMaximum.keySet().retainAll(lobbies.stream().map(Lobby::id).toList());
        for (Lobby lobby : lobbies) {
            configuredMaximum.put(lobby.id(), lobby.maximum());
        }
        if (!subscribed) {
            subscribed = true;
            bus.subscribe(channel, this::onFrame);
        }
    }

    @Override
    public void close() {
        bus.close();
    }

    void onFrame(byte[] frame) {
        Objects.requireNonNull(frame, "frame");
        @Nullable Sink target = sink;
        if (target == null) {
            return;
        }
        String[] fields = new String(frame, StandardCharsets.UTF_8).trim().split(SEPARATOR, -1);
        if (fields.length != FIELDS) {
            return;
        }
        LobbyId lobby;
        int players;
        int maximum;
        try {
            lobby = new LobbyId(fields[0].trim());
            players = Integer.parseInt(fields[1].trim());
            maximum = Integer.parseInt(fields[2].trim());
        } catch (IllegalArgumentException notOurFrame) {
            return;
        }
        @Nullable Integer known = configuredMaximum.get(lobby);
        if (known == null) {
            return;
        }
        target.accept(lobby, LobbyStatus.of(Math.max(0, players), maximum > 0 ? Math.min(maximum, known) : known));
    }
}
