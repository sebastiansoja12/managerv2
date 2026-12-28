package com.warehouse.delivery.domain.model;

import java.time.Clock;
import java.time.LocalDateTime;

import com.warehouse.commonassets.identificator.DeliveryId;

public class DeliveryFactory {

    private final Clock clock;

    public DeliveryFactory(final Clock clock) {
        this.clock = clock;
    }

    public Delivery create(final CreateDeliveryCommand command) {
        return new Delivery(DeliveryId.generate(), command, LocalDateTime.now(clock));
    }
}
