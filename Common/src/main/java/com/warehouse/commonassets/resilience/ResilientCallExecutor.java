package com.warehouse.commonassets.resilience;

import java.util.function.Supplier;

import io.github.resilience4j.circuitbreaker.CallNotPermittedException;
import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import io.github.resilience4j.retry.Retry;

public class ResilientCallExecutor {

    private final String name;
    private final CircuitBreaker circuitBreaker;
    private final Retry retry;

    public ResilientCallExecutor(final String name, final CircuitBreaker circuitBreaker, final Retry retry) {
        this.name = name;
        this.circuitBreaker = circuitBreaker;
        this.retry = retry;
    }

    public static ResilientCallExecutor of(final String name, final ResiliencePolicy policy) {
        return new ResilientCallExecutor(name, CircuitBreaker.of(name, policy.circuitBreakerConfig()),
                Retry.of(name, policy.retryConfig()));
    }

    public <T> T execute(final Supplier<T> call) {
        return guarded(CircuitBreaker.decorateSupplier(circuitBreaker, call));
    }

    public <T> T executeWithRetry(final Supplier<T> call) {
        return guarded(Retry.decorateSupplier(retry, CircuitBreaker.decorateSupplier(circuitBreaker, call)));
    }

    private <T> T guarded(final Supplier<T> call) {
        try {
            return call.get();
        } catch (final CallNotPermittedException exception) {
            throw new ServiceUnavailableException(name);
        }
    }
}
