package com.warehouse.deliveryhandover.api.dto;

import com.warehouse.commonassets.identificator.TrackingNumber;

public record DeliveryHandoverShipmentDto(TrackingNumber trackingNumber, String handoverCode) {

    @Override
    public String toString() {
        return "DeliveryHandoverShipmentDto[trackingNumber=%s, handoverCode=****]".formatted(trackingNumber);
    }
}
