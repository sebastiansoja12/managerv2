package com.warehouse.delivery.infrastructure.adapter.primary.api;

import com.warehouse.commonassets.enumeration.delivery.DeliveryAttemptResult;
import com.warehouse.commonassets.enumeration.delivery.DeliveryMethod;
import com.warehouse.commonassets.enumeration.delivery.DeliveryStatus;
import com.warehouse.commonassets.enumeration.delivery.DeliveryStepStatus;

import java.time.LocalDateTime;

public record DeliveryListItemApiDto(DeliveryIdDto id,
                                     DeliveryTargetApiDto target,
                                     DeliveryStatus status,
                                     DepartmentIdDto originDepartmentId,
                                     DepartmentIdDto destinationDepartmentId,
                                     DepartmentIdDto currentDepartmentId,
                                     DeliveryMethod method,
                                     int stepCount,
                                     LocalDateTime createdAt,
                                     LocalDateTime closedAt,
                                     SupplierIdDto supplierId,
                                     DeliveryStepStatus lastStepStatus,
                                     DeliveryAttemptResult attemptResult) {
}
