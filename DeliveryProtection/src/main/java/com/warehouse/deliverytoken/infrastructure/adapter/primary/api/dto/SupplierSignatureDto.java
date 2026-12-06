package com.warehouse.deliverytoken.infrastructure.adapter.primary.api.dto;

import java.util.UUID;

public record SupplierSignatureDto(UUID deliveryId,
                                   Long parcelId,
                                   String token) {
}
