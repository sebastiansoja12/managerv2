package com.warehouse.deliveryhandover.domain.vo;

import com.warehouse.commonassets.identificator.TrackingNumber;

public record HandoverShipment(TrackingNumber trackingNumber, HandoverCode code) {
}
