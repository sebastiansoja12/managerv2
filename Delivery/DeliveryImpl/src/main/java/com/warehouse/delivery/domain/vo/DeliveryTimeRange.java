package com.warehouse.delivery.domain.vo;

import java.time.LocalDateTime;

public record DeliveryTimeRange(LocalDateTime fromInclusive, LocalDateTime toExclusive) {

    public DeliveryTimeRange {
        if (!fromInclusive.isBefore(toExclusive)) {
            throw new IllegalArgumentException("Delivery time range must start before it ends");
        }
    }
}
