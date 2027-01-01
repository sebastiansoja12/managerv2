package com.warehouse.delivery.api.dto;

import java.time.LocalDateTime;

import com.warehouse.commonassets.enumeration.delivery.DeliveryAttemptResult;
import com.warehouse.commonassets.enumeration.delivery.DeliveryMethod;
import com.warehouse.commonassets.enumeration.delivery.DeliveryStatus;
import com.warehouse.commonassets.enumeration.delivery.DeliveryStepStatus;
import com.warehouse.commonassets.identificator.DeliveryId;
import com.warehouse.commonassets.identificator.DepartmentId;
import com.warehouse.commonassets.identificator.SupplierId;

public record CourierWorkItemDto(DeliveryId deliveryId,
                                 DeliveryTargetDto target,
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
