package com.warehouse.delivery.domain.vo;

import java.time.LocalDateTime;

import com.warehouse.commonassets.identificator.DeliveryId;

public record DeliveryAssignmentCursor(LocalDateTime eventTime, DeliveryId deliveryId) {
}
