package com.warehouse.delivery.api.dto;

import java.time.LocalDateTime;

import com.warehouse.commonassets.identificator.DeliveryId;

public record AssignmentPositionDto(LocalDateTime eventTime, DeliveryId deliveryId) {
}
