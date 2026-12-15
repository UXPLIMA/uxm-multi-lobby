package com.uxplima.multilobby.adapter.outbound;

import java.util.Objects;
import java.util.function.Consumer;

import com.uxplima.uxmlib.redis.LettuceRedisBus;
import com.uxplima.uxmlib.redis.RedisBus;
import io.lettuce.core.RedisClient;

public final class LettuceRedis {

    private LettuceRedis() {}

    public static final String CLIENT_CLASS = "io.lettuce.core.RedisClient";

    public static RedisBus open(String uri, Consumer<String> warn) {
        Objects.requireNonNull(uri, "uri");
        Objects.requireNonNull(warn, "warn");
        return new LettuceRedisBus(RedisClient.create(uri), warn);
    }
}
