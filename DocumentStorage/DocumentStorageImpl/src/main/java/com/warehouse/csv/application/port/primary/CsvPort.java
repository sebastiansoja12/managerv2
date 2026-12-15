package com.warehouse.csv.application.port.primary;

import com.warehouse.commonassets.identificator.ShipmentId;
import com.warehouse.commonassets.identificator.TrackingNumber;
import com.warehouse.csv.application.port.primary.result.CsvDocument;

public interface CsvPort {

    CsvDocument export(ShipmentId shipmentId);

    CsvDocument export(TrackingNumber trackingNumber);
}
