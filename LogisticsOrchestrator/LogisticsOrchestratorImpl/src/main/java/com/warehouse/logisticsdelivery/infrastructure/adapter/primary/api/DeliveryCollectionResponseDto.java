package com.warehouse.logisticsdelivery.infrastructure.adapter.primary.api;

import java.time.LocalDateTime;

public record DeliveryCollectionResponseDto(String supplierId, String vehicleId, LocalDateTime collectedAt) {
}
