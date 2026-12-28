package com.warehouse.delivery.application.port.secondary;

import java.util.Collection;
import java.util.Map;

import com.warehouse.commonassets.identificator.ShipmentId;

public interface ShipmentServicePort {

    Map<ShipmentId, String> findRecipientPostalCodes(final Collection<ShipmentId> shipmentIds);
}
