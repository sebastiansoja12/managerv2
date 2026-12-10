package com.warehouse.deliveryprotection.identificator;

import jakarta.persistence.Embeddable;

@Embeddable
public record ReturnTokenLookupFailureId(Long value) {

    public static ReturnTokenLookupFailureId nextId() {
        return new ReturnTokenLookupFailureId(TimeOrderedIdGenerator.nextValue());
    }
}
