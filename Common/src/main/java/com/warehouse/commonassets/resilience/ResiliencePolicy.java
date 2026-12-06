package com.warehouse.commonassets.resilience;

import java.time.Duration;

import io.github.resilience4j.circuitbreaker.CallNotPermittedException;
import io.github.resilience4j.circuitbreaker.CircuitBreakerConfig;
import io.github.resilience4j.core.IntervalFunction;
import io.github.resilience4j.retry.RetryConfig;

public record ResiliencePolicy(int maxAttempts,
                               Duration initialWait,
                               double backoffMultiplier,
                               float failureRateThreshold,
                               int slidingWindowSize,
                               int minimumNumberOfCalls,
                               Duration waitInOpenState) {

    public CircuitBreakerConfig circuitBreakerConfig() {
        return CircuitBreakerConfig.custom()
                .failureRateThreshold(failureRateThreshold)
                .slidingWindowSize(slidingWindowSize)
                .minimumNumberOfCalls(minimumNumberOfCalls)
                .waitDurationInOpenState(waitInOpenState)
                .automaticTransitionFromOpenToHalfOpenEnabled(true)
                .recordException(new TransientFailure())
                .build();
    }

    public RetryConfig retryConfig() {
        return RetryConfig.custom()
                .maxAttempts(maxAttempts)
                .intervalFunction(IntervalFunction.ofExponentialBackoff(initialWait, backoffMultiplier))
                .retryOnException(new TransientFailure())
                .ignoreExceptions(CallNotPermittedException.class)
                .build();
    }
}
