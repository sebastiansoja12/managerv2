package com.warehouse.qrcode.application.port.secondary;

import com.warehouse.commonassets.identificator.TrackingNumber;
import com.warehouse.qrcode.domain.model.Shipment;
import com.warehouse.commonassets.identificator.ShipmentId;

public interface ShipmentServicePort {
    Shipment find(final ShipmentId shipmentId);

    ShipmentId findShipmentId(final TrackingNumber trackingNumber);
}
