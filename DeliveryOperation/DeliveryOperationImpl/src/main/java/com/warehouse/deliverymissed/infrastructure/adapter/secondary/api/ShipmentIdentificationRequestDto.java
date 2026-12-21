package com.warehouse.deliverymissed.infrastructure.adapter.secondary.api;

import com.warehouse.commonassets.identificator.TrackingNumber;

public record ShipmentIdentificationRequestDto(TrackingNumber trackingNumber) {
}
