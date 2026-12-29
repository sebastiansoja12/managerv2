package com.warehouse.delivery.infrastructure.adapter.primary.api;

import jakarta.validation.Valid;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotNull;

import com.warehouse.commonassets.enumeration.delivery.DeliveryMethod;
import com.warehouse.commonassets.enumeration.delivery.PickupMethod;

public record CreateDeliveryApiRequest(@NotNull @Valid DeliveryTargetApiDto target,
                                       @NotNull @Valid DepartmentIdDto originDepartmentId,
                                       @NotNull PickupMethod pickupMethod,
                                       @Valid PickupPointIdDto originPickupPointId,
                                       @NotNull @Valid DepartmentIdDto destinationDepartmentId,
                                       @NotNull DeliveryMethod deliveryMethod,
                                       @Valid PickupPointIdDto destinationPickupPointId,
                                       @NotNull Boolean signatureRequired) {

    @AssertTrue(message = "Pickup point is required for the selected method")
    public boolean isPickupPointProvided() {
        return (originPickupPointId != null
                || pickupMethod != PickupMethod.PICKUP_POINT && pickupMethod != PickupMethod.LOCKER)
                && (destinationPickupPointId != null
                || deliveryMethod != DeliveryMethod.PICKUP_POINT && deliveryMethod != DeliveryMethod.LOCKER);
    }
}
