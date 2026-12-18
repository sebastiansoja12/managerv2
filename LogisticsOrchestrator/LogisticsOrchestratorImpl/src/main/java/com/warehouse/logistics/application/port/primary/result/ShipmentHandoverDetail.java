package com.warehouse.logistics.application.port.primary.result;

import com.warehouse.commonassets.identificator.ShipmentId;
import com.warehouse.commonassets.identificator.TrackingNumber;

public record ShipmentHandoverDetail(TrackingNumber trackingNumber,
                                     ShipmentId shipmentId,
                                     boolean handedOver,
                                     String errorCode,
                                     String errorMessage) {
}
