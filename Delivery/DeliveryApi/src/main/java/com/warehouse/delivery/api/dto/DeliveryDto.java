package com.warehouse.delivery.api.dto;

import java.time.LocalDateTime;
import java.util.List;

import com.warehouse.commonassets.enumeration.delivery.DeliveryCancelReason;
import com.warehouse.commonassets.enumeration.delivery.DeliveryStatus;
import com.warehouse.commonassets.identificator.DeliveryId;
import com.warehouse.commonassets.identificator.DepartmentId;
import com.warehouse.commonassets.identificator.SupplierId;
import com.warehouse.commonassets.identificator.VehicleId;

public record DeliveryDto(DeliveryId deliveryId,
                          DeliveryTargetDto target,
                          DeliveryStatus status,
                          DeliveryCancelReason cancelReason,
                          DeliveryRouteDto route,
                          DepartmentId currentDepartmentId,
                          SupplierId supplierId,
                          VehicleId vehicleId,
                          DeliveryConditionsDto conditions,
                          LocalDateTime createdAt,
                          LocalDateTime closedAt,
                          List<DeliveryStepDto> steps) {
}
