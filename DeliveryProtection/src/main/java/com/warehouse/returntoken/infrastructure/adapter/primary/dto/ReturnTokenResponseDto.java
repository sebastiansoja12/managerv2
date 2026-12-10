package com.warehouse.returntoken.infrastructure.adapter.primary.dto;

import java.util.List;

public record ReturnTokenResponseDto(List<ReturnPackageResponseDto> returnPackageResponses, SupplierIdDto supplierId) {
}
