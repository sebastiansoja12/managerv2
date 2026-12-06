package com.warehouse.deliveryreturn.infrastructure.adapter.secondary.api.dto;

import java.util.List;

public record ReturnTokenRequestDto(List<ReturnPackageRequestDto> returnPackageRequests, SupplierIdDto supplierId) {
}
