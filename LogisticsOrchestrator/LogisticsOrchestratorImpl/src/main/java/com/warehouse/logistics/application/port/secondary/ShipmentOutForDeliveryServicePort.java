package com.warehouse.logistics.application.port.secondary;

import com.warehouse.commonassets.identificator.ShipmentId;
import com.warehouse.commonassets.identificator.TrackingNumber;

public interface ShipmentOutForDeliveryServicePort {
    ShipmentId findShipmentId(final TrackingNumber trackingNumber);

    ShipmentId sendOutForDelivery(final TrackingNumber trackingNumber);
}
