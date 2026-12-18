package com.warehouse.deliveryhandover.domain.vo;

import com.warehouse.commonassets.identificator.TrackingNumber;
import com.warehouse.deliveryhandover.domain.enumeration.HandoverType;

public record HandoverShipment(TrackingNumber trackingNumber, HandoverCode code, HandoverType handoverType) {
}
