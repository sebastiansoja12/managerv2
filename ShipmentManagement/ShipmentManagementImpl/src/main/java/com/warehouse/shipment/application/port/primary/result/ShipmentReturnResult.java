package com.warehouse.shipment.application.port.primary.result;

import com.warehouse.commonassets.identificator.ShipmentId;
import com.warehouse.commonassets.identificator.TrackingNumber;

public record ShipmentReturnResult(ShipmentId shipmentId, ShipmentId returnShipmentId,
                                   TrackingNumber returnTrackingNumber) {
}
