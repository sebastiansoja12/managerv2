package com.warehouse.deliveryreturn.infrastructure.adapter.secondary.api.dto;

import java.util.UUID;

public record ReturnPackageRequestDto(UUID id, ShipmentIdDto shipmentId, DepartmentIdDto departmentId,
                                      String deliveryStatus, Boolean locked) {
}
