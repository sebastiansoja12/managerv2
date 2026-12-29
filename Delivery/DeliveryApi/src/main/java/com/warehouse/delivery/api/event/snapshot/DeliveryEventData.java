package com.warehouse.delivery.api.event.snapshot;

import java.time.LocalDateTime;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.warehouse.commonassets.enumeration.delivery.DeliveryCancelReason;
import com.warehouse.commonassets.enumeration.delivery.DeliveryStatus;
import com.warehouse.commonassets.identificator.DeliveryId;
import com.warehouse.commonassets.identificator.DepartmentId;
import com.warehouse.commonassets.identificator.PickupPointId;
import com.warehouse.commonassets.identificator.SupplierId;
import com.warehouse.commonassets.identificator.VehicleId;

public record DeliveryEventData(
        DeliveryId deliveryId,
        String targetType,
        String targetId,
        DeliveryStatus status,
        DeliveryCancelReason cancelReason,
        DepartmentId originDepartmentId,
        DepartmentId destinationDepartmentId,
        DepartmentId currentDepartmentId,
        String pickupMethod,
        String deliveryMethod,
        PickupPointId originPickupPointId,
        PickupPointId destinationPickupPointId,
        boolean signatureRequired,
        String instructions,
        @JsonFormat(shape = JsonFormat.Shape.STRING) LocalDateTime createdAt,
        @JsonFormat(shape = JsonFormat.Shape.STRING) LocalDateTime plannedAt,
        @JsonFormat(shape = JsonFormat.Shape.STRING) LocalDateTime closedAt,
        SupplierId supplierId,
        VehicleId vehicleId,
        DeliveryCollectionEventData collectedBy,
        int stepCount,
        DeliveryStepEventData lastStep
) {
}
