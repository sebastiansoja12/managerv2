package com.warehouse.delivery.domain.vo;

import java.time.Instant;
import java.time.LocalDateTime;
import java.util.Objects;

import com.warehouse.commonassets.enumeration.delivery.DeliveryAttemptResult;
import com.warehouse.commonassets.enumeration.delivery.DeliveryMethod;
import com.warehouse.commonassets.enumeration.delivery.DeliveryStatus;
import com.warehouse.commonassets.enumeration.delivery.DeliveryStepStatus;
import com.warehouse.commonassets.identificator.DeliveryId;
import com.warehouse.commonassets.identificator.DepartmentId;
import com.warehouse.commonassets.identificator.SupplierId;

public record DeliveryReadModelSnapshot(DeliveryId deliveryId,
                                        DeliveryTarget target,
                                        DeliveryStatus status,
                                        DepartmentId originDepartmentId,
                                        DepartmentId destinationDepartmentId,
                                        DepartmentId currentDepartmentId,
                                        DeliveryMethod deliveryMethod,
                                        int stepCount,
                                        LocalDateTime createdAt,
                                        LocalDateTime closedAt,
                                        SupplierId supplierId,
                                        DeliveryStepStatus lastStepStatus,
                                        DeliveryAttemptResult attemptResult,
                                        Instant occurredAt) {

    public DeliveryReadModelSnapshot {
        Objects.requireNonNull(deliveryId, "Delivery id cannot be null");
        Objects.requireNonNull(occurredAt, "Delivery read model occurrence time cannot be null");
    }

    public DeliveryReadModelSnapshot(final DeliverySnapshot delivery, final Instant occurredAt) {
        this(delivery.deliveryId(), delivery.target(), delivery.status(), delivery.origin().departmentId(),
                delivery.destination().departmentId(), delivery.currentDepartmentId(),
                delivery.destination().method(), delivery.steps().size(), delivery.createdAt(), delivery.closedAt(),
                delivery.carrier() == null ? null : delivery.carrier().supplierId(),
                delivery.steps().getLast().status(), delivery.steps().getLast().attemptResult(), occurredAt);
    }
}
