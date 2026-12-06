package com.warehouse.deliveryreturn.infrastructure.adapter.secondary.api.dto;

import java.util.List;

public record ReturnTokenResponseDto(List<ReturnPackageResponseDto> returnPackageResponses, SupplierIdDto supplierId) {
}
