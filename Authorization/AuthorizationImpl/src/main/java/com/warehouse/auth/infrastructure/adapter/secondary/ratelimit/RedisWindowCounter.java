package com.warehouse.auth.infrastructure.adapter.secondary.ratelimit;

import java.time.Duration;
import java.util.List;
import java.util.Optional;

import org.springframework.dao.DataAccessException;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class RedisWindowCounter {

    private static final Logger log = LoggerFactory.getLogger(RedisWindowCounter.class);

    private static final DefaultRedisScript<Long> INCREMENT_SCRIPT = new DefaultRedisScript<>(
            "local count = redis.call('INCR', KEYS[1]) "
                    + "if count == 1 then redis.call('PEXPIRE', KEYS[1], ARGV[1]) end "
                    + "return count",
            Long.class);

    private final StringRedisTemplate redisTemplate;

    private final Duration window;

    public RedisWindowCounter(final StringRedisTemplate redisTemplate, final Duration window) {
        this.redisTemplate = redisTemplate;
        this.window = window;
    }

    public Optional<Long> increment(final String key) {
        try {
            return Optional.ofNullable(redisTemplate.execute(INCREMENT_SCRIPT, List.of(key),
                    String.valueOf(window.toMillis())));
        } catch (final DataAccessException exception) {
            log.warn("Redis rate limit counter unavailable, request not counted: {}", exception.getMessage());
            return Optional.empty();
        }
    }

    public Optional<Long> current(final String key) {
        try {
            return Optional.ofNullable(redisTemplate.opsForValue().get(key)).map(Long::parseLong);
        } catch (final DataAccessException | NumberFormatException exception) {
            log.warn("Redis rate limit counter unavailable, treating key as not limited: {}", exception.getMessage());
            return Optional.empty();
        }
    }

    public void delete(final String key) {
        try {
            redisTemplate.delete(key);
        } catch (final DataAccessException exception) {
            log.warn("Redis rate limit counter reset failed: {}", exception.getMessage());
        }
    }
}
