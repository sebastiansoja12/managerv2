package com.warehouse.delivery.domain.vo;

import java.time.Instant;
import java.util.Objects;

import com.warehouse.delivery.domain.model.Delivery;

public record DeliveryReadModelSnapshot(DeliverySnapshot delivery, Instant occurredAt) {

    public DeliveryReadModelSnapshot {
        Objects.requireNonNull(delivery, "Delivery cannot be null");
        Objects.requireNonNull(occurredAt, "Delivery read model occurrence time cannot be null");
    }

    public DeliveryStepSnapshot lastStep() {
        return delivery.steps().getLast();
    }
}
