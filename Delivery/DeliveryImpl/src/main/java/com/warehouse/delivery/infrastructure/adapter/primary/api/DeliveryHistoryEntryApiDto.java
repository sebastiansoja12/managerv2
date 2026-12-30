package com.warehouse.delivery.infrastructure.adapter.primary.api;

import java.time.Instant;

import com.warehouse.commonassets.enumeration.delivery.DeliveryAttemptResult;
import com.warehouse.commonassets.enumeration.delivery.DeliveryStatus;
import com.warehouse.commonassets.enumeration.delivery.DeliveryStepStatus;
import com.warehouse.delivery.domain.enumeration.DeliveryHistoryEventType;

public record DeliveryHistoryEntryApiDto(DeliveryHistoryEventType eventType,
                                         Instant occurredAt,
                                         UserIdDto userId,
                                         DeliveryStatus status,
                                         DeliveryStepStatus lastStepStatus,
                                         DeliveryAttemptResult attemptResult,
                                         DeliveryOriginApiDto origin,
                                         DeliveryDestinationApiDto destination,
                                         DeliveryCarrierApiDto carrier,
                                         DeliveryCollectionApiDto collectedBy,
                                         DeliveryConditionsApiDto conditions,
                                         int stepCount) {
}
