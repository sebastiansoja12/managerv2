package com.warehouse.commonassets.security;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZoneOffset;

import org.junit.jupiter.api.Test;

class InMemoryRequestRateLimiterTest {

    private static final Instant NOW = Instant.parse("2026-12-01T10:00:00Z");

    @Test
    void shouldAllowRequestsUpToLimitAndRejectTheNextOne() {
        final RequestRateLimiter limiter = new InMemoryRequestRateLimiter(2, Duration.ofSeconds(10),
                Clock.fixed(NOW, ZoneOffset.UTC));

        assertThat(limiter.tryAcquire("a")).isTrue();
        assertThat(limiter.tryAcquire("a")).isTrue();
        assertThat(limiter.tryAcquire("a")).isFalse();
        assertThat(limiter.tryAcquire("b")).isTrue();
    }

    @Test
    void shouldAllowRequestsAgainWhenWindowPasses() {
        final MutableClock clock = new MutableClock(NOW);
        final RequestRateLimiter limiter = new InMemoryRequestRateLimiter(1, Duration.ofSeconds(10), clock);

        assertThat(limiter.tryAcquire("a")).isTrue();
        assertThat(limiter.tryAcquire("a")).isFalse();

        clock.now = NOW.plusSeconds(11);
        assertThat(limiter.tryAcquire("a")).isTrue();
    }

    private static final class MutableClock extends Clock {

        private Instant now;

        private MutableClock(final Instant now) {
            this.now = now;
        }

        @Override
        public ZoneId getZone() {
            return ZoneOffset.UTC;
        }

        @Override
        public Clock withZone(final ZoneId zone) {
            return this;
        }

        @Override
        public Instant instant() {
            return this.now;
        }
    }
}
