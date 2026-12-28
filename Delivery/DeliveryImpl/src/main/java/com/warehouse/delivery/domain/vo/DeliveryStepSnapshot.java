package com.warehouse.delivery.domain.vo;

import com.warehouse.commonassets.enumeration.delivery.DeliveryStepStatus;
import com.warehouse.commonassets.identificator.*;
import com.warehouse.delivery.domain.enumeration.DeliveryCommentCode;
import com.warehouse.delivery.domain.enumeration.DeliveryStepOutcome;

import java.time.LocalDateTime;


public record DeliveryStepSnapshot(DeliveryStepId id,
                                   DeliveryId deliveryId,
                                   int stepNumber,
                                   LocalDateTime attemptedAt,
                                   DeliveryStepOutcome outcome,
                                   DeliveryStepStatus deliveryStatus,
                                   SignatureId signatureId,
                                   UserId userId,
                                   SupplierId supplierId,
                                   DepartmentId departmentId,
                                   VehicleId vehicleId,
                                   String comment,
                                   DeliveryCommentCode commentCode,
                                   String failureReason,
                                   String token,
                                   HandoverReceipt handoverReceipt) {
}
