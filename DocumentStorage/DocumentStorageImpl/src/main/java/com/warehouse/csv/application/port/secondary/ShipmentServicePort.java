package com.warehouse.csv.application.port.secondary;

import com.warehouse.commonassets.identificator.ShipmentId;
import com.warehouse.commonassets.identificator.TrackingNumber;
import com.warehouse.csv.domain.vo.ShipmentCsv;

public interface ShipmentServicePort {

    ShipmentCsv find(ShipmentId shipmentId);

    ShipmentId findShipmentId(TrackingNumber trackingNumber);
}
