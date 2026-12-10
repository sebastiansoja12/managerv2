package com.warehouse.deliveryprotection.identificator;

import jakarta.persistence.Embeddable;

@Embeddable
public record ReturnTokenId(Long value) {

    public static ReturnTokenId nextId() {
        return new ReturnTokenId(TimeOrderedIdGenerator.nextValue());
    }
}
