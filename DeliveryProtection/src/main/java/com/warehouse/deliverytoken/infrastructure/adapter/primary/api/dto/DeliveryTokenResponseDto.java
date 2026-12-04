package com.warehouse.deliverytoken.infrastructure.adapter.primary.api.dto;

import java.util.List;

public record DeliveryTokenResponseDto(List<SupplierSignatureDto> supplierSignature,
                                       String supplierCode) {
}
