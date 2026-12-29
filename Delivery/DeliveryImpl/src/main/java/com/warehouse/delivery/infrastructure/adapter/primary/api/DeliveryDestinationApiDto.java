package com.warehouse.delivery.infrastructure.adapter.primary.api;

import com.warehouse.commonassets.enumeration.delivery.DeliveryMethod;

public record DeliveryDestinationApiDto(DepartmentIdDto departmentId,
                                        DeliveryMethod method,
                                        PickupPointIdDto pickupPointId) {
}
