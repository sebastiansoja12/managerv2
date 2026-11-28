package com.warehouse.commonassets.identificator;

import jakarta.persistence.Embeddable;

import java.io.Serializable;

@Embeddable
public record TrackingPositionId(Long value) implements Serializable {

    public static TrackingPositionId nextId() {
        return new TrackingPositionId(TimeOrderedIdGenerator.nextValue());
    }
}
