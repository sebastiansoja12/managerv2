package com.warehouse.csv.domain.port.secondary;

import com.warehouse.commonassets.identificator.TrackingNumber;
import com.warehouse.csv.domain.vo.ParcelCsv;

public interface ShipmentServicePort {
    ParcelCsv find(final Long shipmentId);

    Long findShipmentId(final TrackingNumber trackingNumber);
}
