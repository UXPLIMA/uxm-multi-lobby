package com.uxplima.multilobby.adapter.outbound;

import java.time.Duration;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Supplier;

import com.uxplima.multilobby.application.port.LobbyStatusSource;
import com.uxplima.multilobby.domain.Lobby;
import com.uxplima.uxmlib.scheduler.Scheduler;
import com.uxplima.uxmlib.scheduler.TaskHandle;
import org.jspecify.annotations.Nullable;
import org.slf4j.Logger;

public final class ScheduledStatusPoller implements AutoCloseable {

    private final Scheduler scheduler;
    private final Supplier<List<Lobby>> lobbies;
    private final LobbyStatusSource source;
    private final LobbyStatusSource.Sink sink;
    private final Duration interval;
    private final Logger logger;

    private final AtomicBoolean running = new AtomicBoolean();
    private final AtomicBoolean reported = new AtomicBoolean();
    private @Nullable TaskHandle handle;

    public ScheduledStatusPoller(
            Scheduler scheduler,
            Supplier<List<Lobby>> lobbies,
            LobbyStatusSource source,
            LobbyStatusSource.Sink sink,
            Duration interval,
            Logger logger) {
        this.scheduler = Objects.requireNonNull(scheduler, "scheduler");
        this.lobbies = Objects.requireNonNull(lobbies, "lobbies");
        this.source = Objects.requireNonNull(source, "source");
        this.sink = Objects.requireNonNull(sink, "sink");
        this.interval = Objects.requireNonNull(interval, "interval");
        this.logger = Objects.requireNonNull(logger, "logger");
    }

    public void start() {
        this.handle = scheduler.asyncTimer(interval, interval, task -> pass());
    }

    public void refreshNow() {
        scheduler.async(this::pass);
    }

    @Override
    public void close() {
        if (handle != null) {
            handle.cancel();
            handle = null;
        }
        source.close();
    }

    private void pass() {
        if (!running.compareAndSet(false, true)) {
            return;
        }
        try {
            List<Lobby> current = lobbies.get();
            if (!current.isEmpty()) {
                source.refresh(current, sink);
            }
        } catch (RuntimeException sourceFailed) {
            if (reported.compareAndSet(false, true)) {
                logger.warn("The lobby status source failed. Polling continues.", sourceFailed);
            }
        } finally {
            running.set(false);
        }
    }
}
