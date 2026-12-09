package com.warehouse.shipment.infrastructure.dto;

import com.warehouse.commonassets.enumeration.ShipmentStatus;
import com.warehouse.commonassets.identificator.DepartmentId;
import com.warehouse.commonassets.identificator.ShipmentId;
import com.warehouse.commonassets.identificator.TrackingNumber;

public record ShipmentReturnRequestDetailsDto(ShipmentId shipmentId,
                                              TrackingNumber trackingNumber,
                                              ShipmentStatus status,
                                              ShipmentPartyDto recipient,
                                              DepartmentId destinationDepartmentId) {
}
