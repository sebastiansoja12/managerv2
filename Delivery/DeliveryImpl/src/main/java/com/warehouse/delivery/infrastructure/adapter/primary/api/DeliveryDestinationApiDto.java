package com.warehouse.delivery.infrastructure.adapter.primary.api;

import jakarta.validation.Valid;

import com.warehouse.commonassets.enumeration.delivery.DeliveryMethod;

public record DeliveryDestinationApiDto(@Valid DepartmentIdDto departmentId,
                                        DeliveryMethod method,
                                        @Valid PickupPointIdDto pickupPointId) {
}
