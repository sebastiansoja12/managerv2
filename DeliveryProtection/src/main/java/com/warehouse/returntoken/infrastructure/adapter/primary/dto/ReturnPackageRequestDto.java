package com.warehouse.returntoken.infrastructure.adapter.primary.dto;

public record ReturnPackageRequestDto(ShipmentIdDto shipmentId, DepartmentIdDto departmentId, String deliveryStatus,
                                      Boolean locked) {
}
