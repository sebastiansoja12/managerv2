package com.warehouse.returning.infrastructure.adapter.secondary.resilience;

import java.util.function.Supplier;

import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import io.github.resilience4j.circuitbreaker.CircuitBreakerRegistry;
import io.github.resilience4j.retry.Retry;
import io.github.resilience4j.retry.RetryRegistry;

public class ResilientCallExecutor {

    private final CircuitBreakerRegistry circuitBreakerRegistry;
    private final RetryRegistry retryRegistry;

    public ResilientCallExecutor(final CircuitBreakerRegistry circuitBreakerRegistry,
                                 final RetryRegistry retryRegistry) {
        this.circuitBreakerRegistry = circuitBreakerRegistry;
        this.retryRegistry = retryRegistry;
    }

    public <T> T execute(final String name, final Supplier<T> call) {
        return CircuitBreaker.decorateSupplier(circuitBreakerRegistry.circuitBreaker(name), call).get();
    }

    public <T> T executeWithRetry(final String name, final Supplier<T> call) {
        return Retry.decorateSupplier(retryRegistry.retry(name),
                CircuitBreaker.decorateSupplier(circuitBreakerRegistry.circuitBreaker(name), call)).get();
    }

    public void executeWithRetry(final String name, final Runnable call) {
        executeWithRetry(name, () -> {
            call.run();
            return name;
        });
    }
}
