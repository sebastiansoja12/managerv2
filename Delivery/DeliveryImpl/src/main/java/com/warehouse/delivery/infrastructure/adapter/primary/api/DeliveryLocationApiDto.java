package com.warehouse.delivery.infrastructure.adapter.primary.api;

import com.warehouse.commonassets.enumeration.delivery.DeliveryLocationType;

public record DeliveryLocationApiDto(DeliveryLocationType type,
                                     DepartmentIdDto departmentId,
                                     PickupPointIdDto pickupPointId) {
}
