package com.warehouse.deliverytoken.infrastructure.adapter.primary.api.dto;

public record DeliveryPackageRequestDto(DeliveryDto delivery,
                                        ParcelIdDto parcelId) {
}
