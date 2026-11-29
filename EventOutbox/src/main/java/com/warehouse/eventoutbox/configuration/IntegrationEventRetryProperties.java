package com.warehouse.eventoutbox.configuration;

import java.time.Duration;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;

/**
 * Non-blocking retries of integration event listeners: a failed record moves to the group's retry topics with
 * growing delays, then to the group's dead letter topic.
 */
@ConfigurationProperties("manager.events.consumer.retry")
public record IntegrationEventRetryProperties(@DefaultValue("true") boolean enabled,
                                              @DefaultValue("4") int maxAttempts,
                                              @DefaultValue("10s") Duration initialDelay,
                                              @DefaultValue("6") double multiplier,
                                              @DefaultValue("10m") Duration maxDelay) {

    public IntegrationEventRetryProperties {
        if (maxAttempts < 2) {
            throw new IllegalArgumentException("manager.events.consumer.retry.max-attempts must be at least 2");
        }
        if (initialDelay.isNegative() || initialDelay.isZero() || maxDelay.compareTo(initialDelay) < 0) {
            throw new IllegalArgumentException("manager.events.consumer.retry delays must be positive and max-delay >= initial-delay");
        }
        if (multiplier < 1) {
            throw new IllegalArgumentException("manager.events.consumer.retry.multiplier must be at least 1");
        }
    }
}
