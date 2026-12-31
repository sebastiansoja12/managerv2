package com.warehouse.delivery.infrastructure.adapter.primary.api;

import com.warehouse.commonassets.enumeration.delivery.DeliveryAttemptResult;
import com.warehouse.commonassets.enumeration.delivery.DeliveryStepStatus;

import java.time.LocalDateTime;

public record DeliveryStepApiDto(DeliveryStepIdDto id,
                                 int stepNumber,
                                 DeliveryStepStatus status,
                                 DeliveryLocationApiDto location,
                                 DeliveryAttemptResult attemptResult,
                                 LocalDateTime occurredAt,
                                 UserIdDto userId,
                                 DeliveryCarrierApiDto carrier,
                                 String comment,
                                 SignatureIdDto signatureId,
                                 HandoverReceiptApiDto handoverReceipt) {
}
