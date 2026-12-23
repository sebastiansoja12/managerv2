package com.warehouse.commonassets.identificator;

import jakarta.persistence.Embeddable;

import java.io.Serializable;

@Embeddable
public record DeliveryRejectId(Long value) implements Serializable {

    public static DeliveryRejectId nextId() {
        return new DeliveryRejectId(TimeOrderedIdGenerator.nextValue());
    }
}
