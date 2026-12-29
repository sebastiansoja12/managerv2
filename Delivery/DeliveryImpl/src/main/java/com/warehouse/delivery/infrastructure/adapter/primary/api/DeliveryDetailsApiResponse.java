package com.warehouse.delivery.infrastructure.adapter.primary.api;

import com.warehouse.commonassets.enumeration.delivery.DeliveryCancelReason;
import com.warehouse.commonassets.enumeration.delivery.DeliveryStatus;

import java.time.LocalDateTime;
import java.util.List;

public record DeliveryDetailsApiResponse(DeliveryIdDto id,
                                         DeliveryTargetApiDto target,
                                         DeliveryStatus status,
                                         DeliveryCancelReason cancelReason,
                                         DeliveryOriginApiDto origin,
                                         DeliveryDestinationApiDto destination,
                                         DeliveryCarrierApiDto carrier,
                                         DeliveryCollectionApiDto collectedBy,
                                         DepartmentIdDto currentDepartmentId,
                                         LocalDateTime acceptedAt,
                                         DeliveryConditionsApiDto conditions,
                                         LocalDateTime createdAt,
                                         LocalDateTime closedAt,
                                         List<DeliveryStepApiDto> steps) {
}
