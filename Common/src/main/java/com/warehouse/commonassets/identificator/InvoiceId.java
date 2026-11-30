package com.warehouse.commonassets.identificator;

import jakarta.persistence.Embeddable;

import java.io.Serializable;

@Embeddable
public record InvoiceId(Long value) implements Serializable {

    public static InvoiceId nextId() {
        return new InvoiceId(TimeOrderedIdGenerator.nextValue());
    }
}
