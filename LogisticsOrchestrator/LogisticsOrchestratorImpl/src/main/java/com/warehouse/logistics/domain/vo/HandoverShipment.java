package com.warehouse.logistics.domain.vo;

import com.warehouse.commonassets.identificator.TrackingNumber;
import com.warehouse.logistics.domain.enumeration.HandoverType;

public record HandoverShipment(TrackingNumber trackingNumber, HandoverCode code, HandoverType handoverType) {
}
