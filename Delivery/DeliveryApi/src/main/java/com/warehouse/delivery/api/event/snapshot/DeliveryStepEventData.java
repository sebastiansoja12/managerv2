package com.warehouse.delivery.api.event.snapshot;

import java.time.LocalDateTime;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.warehouse.commonassets.enumeration.delivery.DeliveryAttemptResult;
import com.warehouse.commonassets.enumeration.delivery.DeliveryLocationType;
import com.warehouse.commonassets.enumeration.delivery.DeliveryStepStatus;
import com.warehouse.commonassets.identificator.DepartmentId;
import com.warehouse.commonassets.identificator.PickupPointId;
import com.warehouse.commonassets.identificator.SupplierId;
import com.warehouse.commonassets.identificator.UserId;
import com.warehouse.commonassets.identificator.VehicleId;

public record DeliveryStepEventData(
        int stepNumber,
        DeliveryStepStatus status,
        DeliveryLocationType locationType,
        DepartmentId currentDepartmentId,
        PickupPointId pickupPointId,
        DeliveryAttemptResult attemptResult,
        @JsonFormat(shape = JsonFormat.Shape.STRING) LocalDateTime occurredAt,
        UserId userId,
        SupplierId supplierId,
        VehicleId vehicleId,
        String comment
) {
}
