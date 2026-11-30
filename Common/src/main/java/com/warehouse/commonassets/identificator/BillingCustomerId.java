package com.warehouse.commonassets.identificator;

import jakarta.persistence.Embeddable;

import java.io.Serializable;

@Embeddable
public record BillingCustomerId(Long value) implements Serializable {

    public static BillingCustomerId nextId() {
        return new BillingCustomerId(TimeOrderedIdGenerator.nextValue());
    }
}
