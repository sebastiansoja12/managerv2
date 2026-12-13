package com.warehouse.deliveryprotection.identificator;

import jakarta.persistence.Embeddable;

@Embeddable
public record HandoverTokenId(Long value) {

    public static HandoverTokenId nextId() {
        return new HandoverTokenId(TimeOrderedIdGenerator.nextValue());
    }
}
