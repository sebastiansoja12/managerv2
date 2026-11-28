package com.warehouse.commonassets.identificator;

import jakarta.persistence.Embeddable;

import java.io.Serializable;

@Embeddable
public record CarrierId(Long value) implements ObjectValue<Long>, Serializable {

    public static CarrierId of(final Long value) {
        return value == null ? null : new CarrierId(value);
    }

    public static CarrierId generate() {
        return new CarrierId(TimeOrderedIdGenerator.nextValue());
    }

    public Long getValue() {
        return value;
    }
}
