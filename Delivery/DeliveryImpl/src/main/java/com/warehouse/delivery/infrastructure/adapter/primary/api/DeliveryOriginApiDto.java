package com.warehouse.delivery.infrastructure.adapter.primary.api;

import com.warehouse.commonassets.enumeration.delivery.PickupMethod;

public record DeliveryOriginApiDto(DepartmentIdDto departmentId,
                                   PickupMethod method,
                                   PickupPointIdDto pickupPointId) {
}
