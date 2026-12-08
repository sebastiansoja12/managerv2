package com.warehouse.shipment.application.port.primary.result;

import com.warehouse.commonassets.identificator.ShipmentId;
import com.warehouse.commonassets.identificator.TrackingNumber;

public record ShipmentRejectionResult(ShipmentId shipmentId, ShipmentId newShipmentId, TrackingNumber newTrackingNumber) {
}
