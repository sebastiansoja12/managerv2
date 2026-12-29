package com.warehouse.delivery.domain.vo;

import com.warehouse.commonassets.enumeration.delivery.DeliveryLocationType;
import com.warehouse.commonassets.identificator.DepartmentId;
import com.warehouse.commonassets.identificator.PickupPointId;
import com.warehouse.commonassets.enumeration.delivery.PickupMethod;

public record DeliveryOrigin(DepartmentId departmentId, PickupMethod method, PickupPointId pickupPointId) {

    public DeliveryOrigin withDepartment(final DepartmentId newDepartmentId) {
        return new DeliveryOrigin(newDepartmentId, method, pickupPointId);
    }

    public DeliveryLocation location() {
        return switch (method) {
            case COURIER -> DeliveryLocation.of(DeliveryLocationType.SENDER, departmentId);
            case PICKUP_POINT -> new DeliveryLocation(DeliveryLocationType.PICKUP_POINT, departmentId, pickupPointId);
            case LOCKER -> new DeliveryLocation(DeliveryLocationType.LOCKER, departmentId, pickupPointId);
            case DEPARTMENT -> DeliveryLocation.of(DeliveryLocationType.DEPARTMENT, departmentId);
            case null -> DeliveryLocation.of(DeliveryLocationType.DEPARTMENT, departmentId);
        };
    }
}
