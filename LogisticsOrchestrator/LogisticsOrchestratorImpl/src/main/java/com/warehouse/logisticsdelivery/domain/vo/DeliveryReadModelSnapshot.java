package com.warehouse.logisticsdelivery.domain.vo;

import com.warehouse.commonassets.enumeration.DeliveryStatus;
import com.warehouse.commonassets.identificator.DeliveryId;
import com.warehouse.commonassets.identificator.DepartmentId;
import com.warehouse.commonassets.identificator.ShipmentId;
import com.warehouse.commonassets.identificator.SupplierId;
import com.warehouse.logisticsdelivery.domain.enumeration.DeliveryLifecycleStatus;
import com.warehouse.logisticsdelivery.domain.enumeration.DeliveryMethod;
import com.warehouse.logisticsdelivery.domain.enumeration.DeliveryStepOutcome;
import com.warehouse.logisticsdelivery.domain.enumeration.DeliveryTargetType;
import com.warehouse.logisticsdelivery.domain.enumeration.DeliveryType;

import java.time.Instant;
import java.time.LocalDateTime;
import java.util.Objects;

public record DeliveryReadModelSnapshot(DeliveryId deliveryId,
                                        ShipmentId shipmentId,
                                        DeliveryTargetType targetType,
                                        String targetId,
                                        DeliveryType type,
                                        DeliveryStatus deliveryStatus,
                                        DeliveryLifecycleStatus status,
                                        DepartmentId originDepartmentId,
                                        DepartmentId destinationDepartmentId,
                                        DepartmentId currentDepartmentId,
                                        DeliveryMethod method,
                                        int stepCount,
                                        LocalDateTime createdAt,
                                        LocalDateTime deliveredAt,
                                        SupplierId supplierId,
                                        DeliveryStatus lastStepStatus,
                                        DeliveryStepOutcome lastStepOutcome,
                                        Instant occurredAt) {

    public DeliveryReadModelSnapshot {
        Objects.requireNonNull(deliveryId, "Delivery ID cannot be null");
        Objects.requireNonNull(occurredAt, "Delivery read model occurrence time cannot be null");
    }

    public DeliveryReadModelSnapshot(final DeliverySnapshot delivery, final Instant occurredAt) {
        this(delivery.deliveryId(), delivery.shipmentId(), delivery.target().type(), delivery.target().id(),
                delivery.type(), delivery.deliveryStatus(), delivery.status(), delivery.originDepartmentId(),
                delivery.destinationDepartmentId(), delivery.currentDepartmentId(), delivery.method(),
                delivery.deliverySteps().size(), delivery.createdAt(), delivery.deliveredAt(), delivery.supplierId(),
                delivery.deliverySteps().isEmpty() ? null : delivery.deliverySteps().getLast().deliveryStatus(),
                delivery.deliverySteps().isEmpty() ? null : delivery.deliverySteps().getLast().outcome(), occurredAt);
    }
}
