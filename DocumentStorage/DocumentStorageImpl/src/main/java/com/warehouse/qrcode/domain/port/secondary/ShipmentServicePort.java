package com.warehouse.qrcode.domain.port.secondary;

import com.warehouse.commonassets.identificator.TrackingNumber;
import com.warehouse.qrcode.domain.model.Shipment;
import com.warehouse.qrcode.domain.vo.ShipmentId;

public interface ShipmentServicePort {
    Shipment find(final ShipmentId shipmentId);

    ShipmentId findShipmentId(final TrackingNumber trackingNumber);
}
