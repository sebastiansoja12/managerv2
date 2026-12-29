package com.warehouse.delivery.domain.vo;

import java.time.LocalDateTime;
import java.util.Objects;

import com.warehouse.commonassets.identificator.UserId;

public record DeliveryStepContext(UserId userId, DeliveryCarrier carrier, LocalDateTime occurredAt) {

    public DeliveryStepContext {
        Objects.requireNonNull(occurredAt, "Step time is required");
    }
}
