package com.warehouse.returning.infrastructure.adapter.secondary.resilience;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.Duration;
import java.util.concurrent.atomic.AtomicInteger;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.ResourceAccessException;

import io.github.resilience4j.circuitbreaker.CallNotPermittedException;
import io.github.resilience4j.circuitbreaker.CircuitBreakerConfig;
import io.github.resilience4j.circuitbreaker.CircuitBreakerRegistry;
import io.github.resilience4j.retry.RetryConfig;
import io.github.resilience4j.retry.RetryRegistry;

class ResilientCallExecutorTest {

    private static final String NAME = "remote";

    private final ResilientCallExecutor executor = new ResilientCallExecutor(
            CircuitBreakerRegistry.of(CircuitBreakerConfig.custom()
                    .slidingWindowSize(4)
                    .minimumNumberOfCalls(4)
                    .failureRateThreshold(50)
                    .waitDurationInOpenState(Duration.ofMinutes(1))
                    .recordException(new TransientFailure())
                    .build()),
            RetryRegistry.of(RetryConfig.custom()
                    .maxAttempts(3)
                    .waitDuration(Duration.ofMillis(1))
                    .retryOnException(new TransientFailure())
                    .ignoreExceptions(CallNotPermittedException.class)
                    .build()));

    @Test
    void shouldRetryTransientFailureUntilCallSucceeds() {
        final AtomicInteger attempts = new AtomicInteger();

        final String result = executor.executeWithRetry(NAME, () -> {
            if (attempts.incrementAndGet() < 3) {
                throw new ResourceAccessException("timeout");
            }
            return "ok";
        });

        assertThat(result).isEqualTo("ok");
        assertThat(attempts.get()).isEqualTo(3);
    }

    @Test
    void shouldNotRetryClientError() {
        final AtomicInteger attempts = new AtomicInteger();

        assertThatThrownBy(() -> executor.executeWithRetry(NAME, () -> {
            attempts.incrementAndGet();
            throw HttpClientErrorException.create(HttpStatus.BAD_REQUEST, "bad", null, null, null);
        })).isInstanceOf(HttpClientErrorException.class);
        assertThat(attempts.get()).isEqualTo(1);
    }

    @Test
    void shouldNotRetryWithoutRetryVariant() {
        final AtomicInteger attempts = new AtomicInteger();

        assertThatThrownBy(() -> executor.execute(NAME, () -> {
            attempts.incrementAndGet();
            throw new ResourceAccessException("timeout");
        })).isInstanceOf(ResourceAccessException.class);
        assertThat(attempts.get()).isEqualTo(1);
    }

    @Test
    void shouldOpenCircuitAfterRepeatedTransientFailuresAndStopCallingRemote() {
        final AtomicInteger attempts = new AtomicInteger();
        for (int call = 0; call < 4; call++) {
            assertThatThrownBy(() -> executor.execute(NAME, () -> {
                attempts.incrementAndGet();
                throw new ResourceAccessException("timeout");
            })).isInstanceOf(ResourceAccessException.class);
        }

        assertThatThrownBy(() -> executor.executeWithRetry(NAME, () -> {
            attempts.incrementAndGet();
            return "ok";
        })).isInstanceOf(CallNotPermittedException.class);
        assertThat(attempts.get()).isEqualTo(4);
    }

    @Test
    void shouldNotOpenCircuitOnClientErrors() {
        for (int call = 0; call < 4; call++) {
            assertThatThrownBy(() -> executor.execute(NAME, () -> {
                throw HttpClientErrorException.create(HttpStatus.CONFLICT, "conflict", null, null, null);
            })).isInstanceOf(HttpClientErrorException.class);
        }

        assertThat(executor.execute(NAME, () -> "ok")).isEqualTo("ok");
    }
}
