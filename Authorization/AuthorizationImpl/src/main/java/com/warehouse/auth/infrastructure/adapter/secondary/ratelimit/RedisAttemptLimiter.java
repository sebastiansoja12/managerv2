package com.warehouse.auth.infrastructure.adapter.secondary.ratelimit;

import com.warehouse.commonassets.security.AttemptLimiter;

public class RedisAttemptLimiter implements AttemptLimiter {

    private final RedisWindowCounter counter;

    private final String keyPrefix;

    private final long maxAttempts;

    public RedisAttemptLimiter(final RedisWindowCounter counter, final String keyPrefix, final long maxAttempts) {
        if (maxAttempts < 1) {
            throw new IllegalArgumentException("Max attempts must be positive");
        }
        this.counter = counter;
        this.keyPrefix = keyPrefix;
        this.maxAttempts = maxAttempts;
    }

    @Override
    public boolean isBlocked(final String key) {
        return counter.current(keyPrefix + key)
                .map(attempts -> attempts >= maxAttempts)
                .orElse(false);
    }

    @Override
    public void recordAttempt(final String key) {
        counter.increment(keyPrefix + key);
    }

    @Override
    public void reset(final String key) {
        counter.delete(keyPrefix + key);
    }
}
