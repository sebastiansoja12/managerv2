package com.warehouse.delivery.domain.vo;

import java.time.Instant;

public record DeliveryRequestTimes(Instant lifecycleRequestedAt, Instant routeRequestedAt) {

    public static DeliveryRequestTimes startedAt(final Instant requestedAt) {
        return new DeliveryRequestTimes(requestedAt, requestedAt);
    }

    public DeliveryRequestTimes withLifecycle(final Instant requestedAt) {
        return new DeliveryRequestTimes(requestedAt, this.routeRequestedAt);
    }

    public DeliveryRequestTimes withRoute(final Instant requestedAt) {
        return new DeliveryRequestTimes(this.lifecycleRequestedAt, requestedAt);
    }

    public boolean isNewLifecycle(final Instant requestedAt) {
        return isNewer(requestedAt, this.lifecycleRequestedAt);
    }

    public boolean isNewRoute(final Instant requestedAt) {
        return isNewer(requestedAt, this.routeRequestedAt);
    }

    private static boolean isNewer(final Instant requestedAt, final Instant lastRequestedAt) {
        return lastRequestedAt == null || requestedAt.isAfter(lastRequestedAt);
    }
}
