package com.warehouse.eventoutbox.outbox.domain.service;

import java.time.Duration;
import java.time.Instant;
import java.util.Optional;

public class OutboxRetryPolicy {

    private static final int MAX_BACKOFF_EXPONENT = 30;

    private final Duration initialDelay;
    private final Duration maxDelay;
    private final int maxAttempts;
    private final Duration transientDelay;

    public OutboxRetryPolicy(final Duration initialDelay, final Duration maxDelay, final int maxAttempts,
                             final Duration transientDelay) {
        if (initialDelay.isNegative() || initialDelay.isZero() || maxDelay.compareTo(initialDelay) < 0) {
            throw new IllegalArgumentException(
                    "Outbox retry initial delay must be positive and not greater than maximum delay");
        }
        if (maxAttempts <= 0) {
            throw new IllegalArgumentException("Outbox retry max attempts must be positive");
        }
        this.initialDelay = initialDelay;
        this.maxDelay = maxDelay;
        if (transientDelay.isNegative() || transientDelay.isZero()) {
            throw new IllegalArgumentException("Outbox transient retry delay must be positive");
        }
        this.maxAttempts = maxAttempts;
        this.transientDelay = transientDelay;
    }

    public Instant nextTransientAttemptAt(final Instant now) {
        return now.plus(this.transientDelay);
    }

    public Optional<Instant> nextAttemptAt(final int failedAttempts, final Instant now) {
        if (failedAttempts >= this.maxAttempts) {
            return Optional.empty();
        }
        final long multiplier = 1L << Math.min(failedAttempts - 1, MAX_BACKOFF_EXPONENT);
        final Duration delay = this.initialDelay.multipliedBy(multiplier);
        return Optional.of(now.plus(delay.compareTo(this.maxDelay) > 0 ? this.maxDelay : delay));
    }
}
