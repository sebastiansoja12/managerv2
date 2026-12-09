package com.warehouse.logistics.application.port.primary.command;

import com.warehouse.commonassets.enumeration.DeliveryStatus;
import com.warehouse.commonassets.identificator.DepartmentCode;
import com.warehouse.commonassets.identificator.SupplierCode;
import com.warehouse.commonassets.identificator.TrackingNumber;

public record ShipmentMissedItem(TrackingNumber trackingNumber, DepartmentCode departmentCode,
                                 SupplierCode supplierCode, DeliveryStatus deliveryStatus) {
}
