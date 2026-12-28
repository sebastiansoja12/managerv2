package com.warehouse.delivery.application.port.primary.result;

import com.warehouse.commonassets.enumeration.delivery.DeliveryAttemptResult;
import com.warehouse.commonassets.enumeration.delivery.DeliveryStepStatus;
import com.warehouse.commonassets.identificator.DeliveryId;
import com.warehouse.commonassets.identificator.DepartmentId;
import com.warehouse.commonassets.identificator.ShipmentId;
import com.warehouse.commonassets.identificator.SupplierId;
import com.warehouse.commonassets.enumeration.delivery.DeliveryStatus;
import com.warehouse.delivery.domain.enumeration.DeliveryMethod;
import com.warehouse.delivery.domain.enumeration.DeliveryTargetType;

import java.time.LocalDateTime;

public record DeliveryReadItem(DeliveryId deliveryId,
                               ShipmentId shipmentId,
                               DeliveryTargetType targetType,
                               String targetId,
                               DeliveryStatus status,
                               DepartmentId originDepartmentId,
                               DepartmentId destinationDepartmentId,
                               DepartmentId currentDepartmentId,
                               DeliveryMethod method,
                               int stepCount,
                               LocalDateTime createdAt,
                               LocalDateTime closedAt,
                               SupplierId supplierId,
                               DeliveryStepStatus lastStepStatus,
                               DeliveryAttemptResult attemptResult) {
}
