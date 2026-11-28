package com.warehouse.commonassets.identificator;

import jakarta.persistence.Embeddable;

import java.io.Serializable;

@Embeddable
public record TrackingSessionId(Long value) implements Serializable {

    public static TrackingSessionId nextId() {
        return new TrackingSessionId(TimeOrderedIdGenerator.nextValue());
    }
}
