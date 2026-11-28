package com.warehouse.commonassets.identificator;

import jakarta.persistence.Embeddable;

import java.io.Serializable;

@Embeddable
public record DriverId(Long value) implements ObjectValue<Long>, Serializable {

    public static DriverId of(final Long value) {
        return value == null ? null : new DriverId(value);
    }

    public static DriverId generate() {
        return new DriverId(TimeOrderedIdGenerator.nextValue());
    }

    public Long getValue() {
        return value;
    }
}
