package com.warehouse.commonassets.security;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class InMemoryRequestRateLimiter implements RequestRateLimiter {

    private static final int CLEANUP_THRESHOLD = 10_000;

    private final int maxRequests;

    private final Duration window;

    private final Clock clock;

    private final Map<String, Window> windows = new ConcurrentHashMap<>();

    public InMemoryRequestRateLimiter(final int maxRequests, final Duration window, final Clock clock) {
        if (maxRequests < 1) {
            throw new IllegalArgumentException("Max requests must be positive");
        }
        this.maxRequests = maxRequests;
        this.window = window;
        this.clock = clock;
    }

    @Override
    public boolean tryAcquire(final String key) {
        final Instant now = this.clock.instant();
        if (this.windows.size() > CLEANUP_THRESHOLD) {
            this.windows.values().removeIf(existing -> !existing.isActive(now));
        }
        final Window current = this.windows.merge(key, new Window(1, now.plus(this.window)),
                (existing, fresh) -> existing.isActive(now)
                        ? new Window(existing.requests() + 1, existing.expiresAt())
                        : fresh);
        return current.requests() <= this.maxRequests;
    }

    private record Window(int requests, Instant expiresAt) {

        boolean isActive(final Instant now) {
            return this.expiresAt.isAfter(now);
        }
    }
}
