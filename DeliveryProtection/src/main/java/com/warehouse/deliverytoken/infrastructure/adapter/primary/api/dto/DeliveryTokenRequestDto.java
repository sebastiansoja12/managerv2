package com.warehouse.deliverytoken.infrastructure.adapter.primary.api.dto;

import java.util.List;

public record DeliveryTokenRequestDto(List<DeliveryPackageRequestDto> deliveryPackageRequests,
                                      SupplierDto supplier) {
}
