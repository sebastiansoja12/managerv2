package com.warehouse.delivery.infrastructure.adapter.primary.api;

import java.time.LocalDateTime;

public record DeliveryCollectionApiDto(SupplierIdDto supplierId,
                                       VehicleIdDto vehicleId,
                                       LocalDateTime collectedAt,
                                       LocalDateTime releasedAt) {
}
