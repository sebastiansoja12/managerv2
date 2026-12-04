package com.warehouse.deliverytoken.infrastructure.adapter.secondary.api.dto;

public record DeliveryPackageRequestDto(DeliveryDto delivery,
                                        SupplierDto supplier,
                                        ParcelIdDto parcelId) {
}
