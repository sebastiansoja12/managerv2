package com.warehouse.delivery.domain.vo;

import java.time.LocalDateTime;

import com.warehouse.commonassets.enumeration.delivery.DeliveryAttemptResult;
import com.warehouse.commonassets.enumeration.delivery.DeliveryStepStatus;
import com.warehouse.commonassets.identificator.DeliveryStepId;
import com.warehouse.commonassets.identificator.SignatureId;
import com.warehouse.commonassets.identificator.UserId;

public record DeliveryStepSnapshot(DeliveryStepId id,
                                   int stepNumber,
                                   DeliveryStepStatus status,
                                   DeliveryLocation location,
                                   DeliveryAttemptResult attemptResult,
                                   LocalDateTime occurredAt,
                                   UserId userId,
                                   DeliveryCarrier carrier,
                                   String comment,
                                   SignatureId signatureId,
                                   HandoverReceipt handoverReceipt) {

    public DeliveryStepSnapshot {
        if ((status == DeliveryStepStatus.ATTEMPT_FAILED) != (attemptResult != null)) {
            throw new IllegalArgumentException("Attempt result does not match step status " + status);
        }
        if (location == null && status != DeliveryStepStatus.UNKNOWN) {
            throw new IllegalArgumentException("Location is required for step status " + status);
        }
    }
}
