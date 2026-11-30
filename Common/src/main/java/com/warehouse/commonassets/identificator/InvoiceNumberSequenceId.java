package com.warehouse.commonassets.identificator;

import jakarta.persistence.Embeddable;

import java.io.Serializable;

@Embeddable
public record InvoiceNumberSequenceId(Long value) implements Serializable {

    public static InvoiceNumberSequenceId nextId() {
        return new InvoiceNumberSequenceId(TimeOrderedIdGenerator.nextValue());
    }
}
