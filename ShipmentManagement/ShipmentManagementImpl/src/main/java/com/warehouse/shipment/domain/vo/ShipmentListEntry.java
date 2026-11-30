package com.warehouse.shipment.domain.vo;

import com.warehouse.commonassets.identificator.PalletTrackingNumber;

public record ShipmentListEntry(ShipmentSnapshot snapshot, ShipmentDeliveryDetails deliveryDetails,
                                boolean incidentReported,
                                PalletTrackingNumber palletTrackingNumber) {
}
