package com.warehouse.deliverytoken.infrastructure.adapter.secondary.api.dto;

import com.warehouse.deliverytoken.infrastructure.adapter.secondary.api.enumeration.ParcelTypeDto;

public record ParcelDto(ParcelIdDto parcelId,
                        ParcelTypeDto parcelType,
                        Long parcelRelatedId,
                        String destination) {
}
