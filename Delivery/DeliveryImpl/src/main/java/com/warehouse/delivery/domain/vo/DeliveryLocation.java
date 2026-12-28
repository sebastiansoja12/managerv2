package com.warehouse.delivery.domain.vo;

import com.warehouse.commonassets.enumeration.delivery.DeliveryLocationType;
import com.warehouse.commonassets.identificator.DepartmentId;
import com.warehouse.commonassets.identificator.PickupPointId;

import java.util.Objects;

public record DeliveryLocation(DeliveryLocationType type, DepartmentId departmentId, PickupPointId pickupPointId) {

    public DeliveryLocation {
        Objects.requireNonNull(type, "Location type is required");
        final boolean pointRequired = type == DeliveryLocationType.PICKUP_POINT || type == DeliveryLocationType.LOCKER;
        if (pointRequired == (pickupPointId == null)) {
            throw new IllegalArgumentException("Pickup point does not match location type " + type);
        }
    }

    public static DeliveryLocation of(final DeliveryLocationType type, final DepartmentId departmentId) {
        return new DeliveryLocation(type, departmentId, null);
    }
}
