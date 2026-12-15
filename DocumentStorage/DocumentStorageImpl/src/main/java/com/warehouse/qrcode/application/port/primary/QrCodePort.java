package com.warehouse.qrcode.application.port.primary;

import com.warehouse.commonassets.identificator.ShipmentId;
import com.warehouse.commonassets.identificator.TrackingNumber;
import com.warehouse.qrcode.application.port.primary.result.ShipmentLabelDocument;

public interface QrCodePort {

    ShipmentLabelDocument exportShipment(ShipmentId shipmentId) throws Exception;

    ShipmentLabelDocument exportShipment(TrackingNumber trackingNumber) throws Exception;
}
