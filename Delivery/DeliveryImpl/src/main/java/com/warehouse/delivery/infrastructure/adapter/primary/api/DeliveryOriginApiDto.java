package com.warehouse.delivery.infrastructure.adapter.primary.api;

import jakarta.validation.Valid;

import com.warehouse.commonassets.enumeration.delivery.PickupMethod;

public record DeliveryOriginApiDto(@Valid DepartmentIdDto departmentId,
                                   PickupMethod method,
                                   @Valid PickupPointIdDto pickupPointId) {
}
