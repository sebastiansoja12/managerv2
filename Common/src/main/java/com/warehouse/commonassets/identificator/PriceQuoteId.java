package com.warehouse.commonassets.identificator;

import jakarta.persistence.Embeddable;

import java.io.Serializable;

@Embeddable
public record PriceQuoteId(Long value) implements Serializable {

    public static PriceQuoteId nextId() {
        return new PriceQuoteId(TimeOrderedIdGenerator.nextValue());
    }
}
