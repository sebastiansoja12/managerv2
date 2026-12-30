package com.warehouse.delivery.infrastructure.adapter.primary.api;

import java.time.LocalDateTime;

import com.warehouse.delivery.domain.enumeration.DeliveryRelationType;

public record DeliveryRelationApiDto(DeliveryIdDto earlierDeliveryId,
                                     DeliveryIdDto laterDeliveryId,
                                     DeliveryRelationType type,
                                     LocalDateTime createdAt) {
}
