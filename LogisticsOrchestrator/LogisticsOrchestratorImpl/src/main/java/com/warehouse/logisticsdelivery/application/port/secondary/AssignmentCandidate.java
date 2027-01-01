package com.warehouse.logisticsdelivery.application.port.secondary;

import com.warehouse.commonassets.identificator.DeliveryId;
import com.warehouse.commonassets.identificator.ShipmentId;
import com.warehouse.logisticsdelivery.domain.vo.DeliveryAssignmentCursor;

public record AssignmentCandidate(DeliveryId deliveryId,
                                  ShipmentId shipmentId,
                                  Long version,
                                  boolean inDestinationDepartment,
                                  boolean awaitingCourier,
                                  DeliveryAssignmentCursor position) {
}
