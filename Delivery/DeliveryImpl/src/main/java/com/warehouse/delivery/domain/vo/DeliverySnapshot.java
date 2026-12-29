package com.warehouse.delivery.domain.vo;

import java.time.LocalDateTime;
import java.util.List;

import com.warehouse.commonassets.enumeration.delivery.DeliveryCancelReason;
import com.warehouse.commonassets.enumeration.delivery.DeliveryStatus;
import com.warehouse.commonassets.identificator.DeliveryId;
import com.warehouse.commonassets.identificator.DepartmentId;

public record DeliverySnapshot(DeliveryId deliveryId,
                               DeliveryTarget target,
                               DeliveryStatus status,
                               DeliveryCancelReason cancelReason,
                               DeliveryOrigin origin,
                               DeliveryDestination destination,
                               DeliveryCarrier carrier,
                               DeliveryCollection collectedBy,
                               DepartmentId currentDepartmentId,
                               LocalDateTime acceptedAt,
                               DeliveryConditions conditions,
                               LocalDateTime createdAt,
                               LocalDateTime closedAt,
                               List<DeliveryStepSnapshot> steps) {

    public DeliverySnapshot {
        steps = List.copyOf(steps);
    }
}
