package com.warehouse.commonassets.identificator;

import jakarta.persistence.Embeddable;


@Embeddable
public record VehicleId(Long value) {

    public static VehicleId generate() {
        return new VehicleId(TimeOrderedIdGenerator.nextValue());
    }
}
