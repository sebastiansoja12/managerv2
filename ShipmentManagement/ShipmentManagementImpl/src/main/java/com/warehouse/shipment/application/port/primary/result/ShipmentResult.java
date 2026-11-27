package com.warehouse.shipment.application.port.primary.result;

import com.warehouse.commonassets.identificator.TrackingNumber;
import com.warehouse.commonassets.identificator.PalletTrackingNumber;
import com.warehouse.shipment.domain.vo.ShipmentDeliveryDetails;
import com.warehouse.shipment.domain.vo.ShipmentSnapshot;

public record ShipmentResult(ShipmentSnapshot snapshot, ShipmentDeliveryDetails deliveryDetails,
                             boolean incidentReported, PalletTrackingNumber palletTrackingNumber,
                             TrackingNumber relatedTrackingNumber) {

    public ShipmentResult(final ShipmentSnapshot snapshot) {
        this(snapshot, null, false, null, null);
    }

    public ShipmentResult(final ShipmentSnapshot snapshot, final ShipmentDeliveryDetails deliveryDetails,
                          final boolean incidentReported, final PalletTrackingNumber palletTrackingNumber) {
        this(snapshot, deliveryDetails, incidentReported, palletTrackingNumber, null);
    }
}
