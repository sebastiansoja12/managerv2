package com.warehouse.pickuppoint.domain.enumeration;

import com.warehouse.commonassets.enumeration.Feature;

public enum PickupPointType {
    SERVICE_POINT(Feature.PICKUP_POINTS),
    PARCEL_LOCKER(Feature.PARCEL_LOCKERS);

    private final Feature requiredFeature;

    PickupPointType(final Feature requiredFeature) {
        this.requiredFeature = requiredFeature;
    }

    public Feature requiredFeature() {
        return requiredFeature;
    }
}
