package com.warehouse.commonassets.identificator;

import jakarta.persistence.Embeddable;

import java.io.Serializable;

@Embeddable
public record PaymentId(Long value) implements Serializable {

    public static PaymentId nextId() {
        return new PaymentId(TimeOrderedIdGenerator.nextValue());
    }
}
