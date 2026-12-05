package com.warehouse.returntoken.infrastructure.adapter.primary.dto;

import java.util.List;

public record ReturnTokenRequestDto(List<ReturnPackageRequestDto> returnPackageRequests, SupplierIdDto supplierId) {
}
