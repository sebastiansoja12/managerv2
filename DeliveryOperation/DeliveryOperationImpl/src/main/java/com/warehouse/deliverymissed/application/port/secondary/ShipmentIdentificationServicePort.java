package com.warehouse.deliverymissed.application.port.secondary;

import java.util.Optional;

import com.warehouse.commonassets.identificator.ProcessId;
import com.warehouse.commonassets.identificator.ShipmentId;
import com.warehouse.commonassets.identificator.TrackingNumber;

public interface ShipmentIdentificationServicePort {

    Optional<ShipmentId> findShipmentId(final ProcessId processId, final TrackingNumber trackingNumber);
}
