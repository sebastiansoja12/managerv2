package com.warehouse.delivery.infrastructure.adapter.primary.api;

import jakarta.validation.Valid;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotNull;

import com.warehouse.commonassets.enumeration.delivery.DeliveryMethod;
import com.warehouse.commonassets.enumeration.delivery.PickupMethod;

public record ChangeDeliveryPlanApiRequest(@NotNull @Valid DeliveryOriginApiDto origin,
                                           @NotNull @Valid DeliveryDestinationApiDto destination,
                                           @NotNull @Valid DeliveryConditionsApiDto conditions) {

    @AssertTrue(message = "Origin department is required")
    public boolean isOriginDepartmentProvided() {
        return origin == null || origin.departmentId() != null;
    }

    @AssertTrue(message = "Delivery method is required")
    public boolean isDeliveryMethodProvided() {
        return destination == null || destination.method() != null;
    }

    @AssertTrue(message = "Pickup point is required for the selected method")
    public boolean isPickupPointProvided() {
        return (origin == null || origin.pickupPointId() != null
                || origin.method() != PickupMethod.PICKUP_POINT && origin.method() != PickupMethod.LOCKER)
                && (destination == null || destination.pickupPointId() != null
                || destination.method() != DeliveryMethod.PICKUP_POINT
                && destination.method() != DeliveryMethod.LOCKER);
    }
}
