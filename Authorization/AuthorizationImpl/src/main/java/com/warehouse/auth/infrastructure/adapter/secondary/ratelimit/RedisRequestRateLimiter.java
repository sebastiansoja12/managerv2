package com.warehouse.auth.infrastructure.adapter.secondary.ratelimit;

import com.warehouse.commonassets.security.RequestRateLimiter;

public class RedisRequestRateLimiter implements RequestRateLimiter {

    private final RedisWindowCounter counter;

    private final String keyPrefix;

    private final long maxRequests;

    public RedisRequestRateLimiter(final RedisWindowCounter counter, final String keyPrefix, final long maxRequests) {
        if (maxRequests < 1) {
            throw new IllegalArgumentException("Max requests must be positive");
        }
        this.counter = counter;
        this.keyPrefix = keyPrefix;
        this.maxRequests = maxRequests;
    }

    @Override
    public boolean tryAcquire(final String key) {
        return counter.increment(keyPrefix + key)
                .map(count -> count <= maxRequests)
                .orElse(true);
    }
}
