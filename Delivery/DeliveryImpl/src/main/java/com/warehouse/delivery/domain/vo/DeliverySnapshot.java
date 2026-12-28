package com.warehouse.delivery.domain.vo;

import java.time.LocalDateTime;
import java.util.List;

import com.warehouse.commonassets.enumeration.delivery.DeliveryStepStatus;
import com.warehouse.commonassets.identificator.*;
import com.warehouse.delivery.domain.enumeration.*;

public record DeliverySnapshot(DeliveryId deliveryId,
                               DeliveryTarget target,
                               ShipmentId shipmentId,
                               DeliveryType type,
                               LocalDateTime createdAt,
                               SupplierId supplierId,
                               VehicleId vehicleId,
                               DeliveryStepStatus deliveryStatus,
                               DeliveryLifecycleStatus status,
                               DepartmentId originDepartmentId,
                               DepartmentId destinationDepartmentId,
                               DepartmentId currentDepartmentId,
                               PickupMethod pickupMethod,
                               DeliveryMethod method,
                               PickupPointId pickupPointId,
                               PickupPointId deliveryPickupPointId,
                               Boolean signatureRequired,
                               String instructions,
                               LocalDateTime plannedAt,
                               LocalDateTime deliveredAt,
                               String token,
                               List<DeliveryStepSnapshot> deliverySteps,
                               DeliveryCollection collectedBy) {

    public DeliverySnapshot {
        deliverySteps = List.copyOf(deliverySteps);
    }

    public boolean describesCurrentShipmentDelivery() {
        return target.type() == DeliveryTargetType.SHIPMENT && type == DeliveryType.OUTBOUND
                && status != DeliveryLifecycleStatus.CANCELED;
    }
}
