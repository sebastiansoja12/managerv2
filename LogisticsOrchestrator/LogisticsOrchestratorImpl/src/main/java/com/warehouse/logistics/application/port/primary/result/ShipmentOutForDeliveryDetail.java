package com.warehouse.logistics.application.port.primary.result;

import com.warehouse.commonassets.identificator.ShipmentId;
import com.warehouse.commonassets.identificator.TrackingNumber;

public record ShipmentOutForDeliveryDetail(TrackingNumber trackingNumber,
                                           ShipmentId shipmentId,
                                           boolean sentOut,
                                           String errorMessage) {

    public static ShipmentOutForDeliveryDetail sentOut(final TrackingNumber trackingNumber,
                                                       final ShipmentId shipmentId) {
        return new ShipmentOutForDeliveryDetail(trackingNumber, shipmentId, true, null);
    }

    public static ShipmentOutForDeliveryDetail failed(final TrackingNumber trackingNumber, final String errorMessage) {
        return new ShipmentOutForDeliveryDetail(trackingNumber, null, false, errorMessage);
    }
}
