package com.warehouse.commonassets.identificator;

import jakarta.persistence.Embeddable;

import java.io.Serializable;

@Embeddable
public record NewsId(Long value) implements Serializable {

    public static NewsId of(final Long value) {
        return new NewsId(value);
    }

    public static NewsId nextId() {
        return new NewsId(TimeOrderedIdGenerator.nextValue());
    }
}
