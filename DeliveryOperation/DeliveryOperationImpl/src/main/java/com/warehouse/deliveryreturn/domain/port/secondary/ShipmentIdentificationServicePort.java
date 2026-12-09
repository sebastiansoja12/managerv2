package com.warehouse.deliveryreturn.domain.port.secondary;

import java.util.Optional;

import com.warehouse.commonassets.identificator.TrackingNumber;
import com.warehouse.deliveryreturn.domain.vo.ReturnShipmentIdentity;

public interface ShipmentIdentificationServicePort {

    Optional<ReturnShipmentIdentity> identifyReturnShipment(final TrackingNumber returnTrackingNumber);
}
