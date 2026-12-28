package com.warehouse.delivery.application.port.primary.result;

import com.warehouse.commonassets.enumeration.delivery.DeliveryAttemptResult;
import com.warehouse.commonassets.enumeration.delivery.DeliveryStatus;
import com.warehouse.commonassets.enumeration.delivery.DeliveryStepStatus;
import com.warehouse.commonassets.identificator.DeliveryId;
import com.warehouse.commonassets.identificator.UserId;
import com.warehouse.delivery.domain.enumeration.DeliveryHistoryEventType;
import com.warehouse.delivery.domain.vo.DeliveryCarrier;
import com.warehouse.delivery.domain.vo.DeliveryCollection;
import com.warehouse.delivery.domain.vo.DeliveryConditions;
import com.warehouse.delivery.domain.vo.DeliveryDestination;
import com.warehouse.delivery.domain.vo.DeliveryOrigin;

import java.time.Instant;

public record DeliveryHistoryEntry(DeliveryId deliveryId,
                                   DeliveryHistoryEventType eventType,
                                   Instant occurredAt,
                                   UserId userId,
                                   DeliveryStatus status,
                                   DeliveryStepStatus lastStepStatus,
                                   DeliveryAttemptResult attemptResult,
                                   DeliveryOrigin origin,
                                   DeliveryDestination destination,
                                   DeliveryCarrier carrier,
                                   DeliveryCollection collectedBy,
                                   DeliveryConditions conditions,
                                   int stepCount) {
}
