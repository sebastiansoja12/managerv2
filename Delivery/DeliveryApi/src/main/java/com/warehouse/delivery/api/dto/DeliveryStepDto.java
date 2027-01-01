package com.warehouse.delivery.api.dto;

import java.time.LocalDateTime;

import com.warehouse.commonassets.enumeration.delivery.DeliveryAttemptResult;
import com.warehouse.commonassets.enumeration.delivery.DeliveryStepStatus;
import com.warehouse.commonassets.identificator.DeliveryStepId;
import com.warehouse.commonassets.identificator.SupplierId;

public record DeliveryStepDto(DeliveryStepId stepId,
                              int stepNumber,
                              DeliveryStepStatus status,
                              DeliveryAttemptResult attemptResult,
                              LocalDateTime occurredAt,
                              SupplierId supplierId,
                              String comment) {
}
