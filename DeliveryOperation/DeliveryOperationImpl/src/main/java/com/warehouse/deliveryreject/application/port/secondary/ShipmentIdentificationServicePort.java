package com.warehouse.deliveryreject.application.port.secondary;

import java.util.Optional;

import com.warehouse.commonassets.identificator.ShipmentId;
import com.warehouse.commonassets.identificator.TrackingNumber;

public interface ShipmentIdentificationServicePort {

    Optional<ShipmentId> findShipmentId(final TrackingNumber trackingNumber);
}
