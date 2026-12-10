package com.warehouse.deliveryreturn.domain.vo;

import com.warehouse.commonassets.identificator.ShipmentId;
import com.warehouse.commonassets.identificator.TrackingNumber;

public record DeliverableShipment(ShipmentId shipmentId,
                                  TrackingNumber trackingNumber,
                                  String senderEmail,
                                  String recipientEmail) {

    public boolean hasSenderEmail() {
        return senderEmail != null && !senderEmail.isBlank();
    }
}
