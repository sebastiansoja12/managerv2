package com.warehouse.deliveryhandover.api.dto;

import com.warehouse.commonassets.identificator.TrackingNumber;

public record DeliveryHandoverShipmentDto(TrackingNumber trackingNumber, String handoverCode, HandoverTypeDto handoverType) {

    @Override
    public String toString() {
        return "DeliveryHandoverShipmentDto[trackingNumber=%s, handoverCode=****, handoverType=%s]"
                .formatted(trackingNumber, handoverType);
    }
}
