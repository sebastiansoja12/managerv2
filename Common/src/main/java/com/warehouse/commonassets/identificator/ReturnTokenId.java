package com.warehouse.commonassets.identificator;

import jakarta.persistence.Embeddable;

import java.io.Serializable;

@Embeddable
public record ReturnTokenId(Long value) implements Serializable {

    public static ReturnTokenId nextId() {
        return new ReturnTokenId(TimeOrderedIdGenerator.nextValue());
    }
}
