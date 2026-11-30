package com.warehouse.pickuppoint.domain.exception;

import com.warehouse.commonassets.enumeration.Feature;
import com.warehouse.pickuppoint.domain.enumeration.PickupPointType;

public class PickupPointTypeNotEnabledException extends RuntimeException {

    public PickupPointTypeNotEnabledException(final PickupPointType type, final Feature feature) {
        super("Pickup point type " + type + " requires operator feature " + feature);
    }
}
