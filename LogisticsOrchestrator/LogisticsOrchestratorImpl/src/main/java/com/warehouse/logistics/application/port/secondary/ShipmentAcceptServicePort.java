package com.warehouse.logistics.application.port.secondary;

import com.warehouse.commonassets.identificator.ProcessId;
import com.warehouse.commonassets.identificator.ShipmentId;
import com.warehouse.commonassets.identificator.SupplierCode;
import com.warehouse.commonassets.identificator.TrackingNumber;

public interface ShipmentAcceptServicePort {

    ShipmentId acceptInDepartment(
            final ProcessId processId,
            final TrackingNumber trackingNumber,
            final SupplierCode deliveringSupplierCode);
}
