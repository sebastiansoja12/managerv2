package com.warehouse.deliverymissed.infrastructure.adapter.secondary.api;

import com.warehouse.commonassets.identificator.ShipmentId;

public record DeliveryInstructionRequestDto(ShipmentId shipmentId) {
}
