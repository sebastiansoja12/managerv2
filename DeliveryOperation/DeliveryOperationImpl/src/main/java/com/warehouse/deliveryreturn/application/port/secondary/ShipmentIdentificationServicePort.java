package com.warehouse.deliveryreturn.application.port.secondary;

import java.util.Optional;

import com.warehouse.commonassets.identificator.TrackingNumber;
import com.warehouse.deliveryreturn.domain.vo.IdentifiedShipment;

public interface ShipmentIdentificationServicePort {

    Optional<IdentifiedShipment> identify(final TrackingNumber trackingNumber);
}
