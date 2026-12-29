package com.warehouse.delivery.domain.vo;

import java.util.Objects;

import com.warehouse.commonassets.enumeration.delivery.DeliveryLocationType;
import com.warehouse.commonassets.identificator.DepartmentId;
import com.warehouse.commonassets.identificator.PickupPointId;
import com.warehouse.commonassets.enumeration.delivery.DeliveryMethod;

public record DeliveryDestination(DepartmentId departmentId, DeliveryMethod method, PickupPointId pickupPointId) {

    public DeliveryDestination {
        Objects.requireNonNull(method, "Delivery method is required");
    }

    public DeliveryDestination withDepartment(final DepartmentId newDepartmentId) {
        return new DeliveryDestination(newDepartmentId, method, pickupPointId);
    }

    public DeliveryLocation location() {
        return switch (method) {
            case COURIER -> DeliveryLocation.of(DeliveryLocationType.RECIPIENT, departmentId);
            case PICKUP_POINT -> new DeliveryLocation(DeliveryLocationType.PICKUP_POINT, departmentId, pickupPointId);
            case LOCKER -> new DeliveryLocation(DeliveryLocationType.LOCKER, departmentId, pickupPointId);
            case DEPARTMENT -> DeliveryLocation.of(DeliveryLocationType.DEPARTMENT, departmentId);
        };
    }
}
