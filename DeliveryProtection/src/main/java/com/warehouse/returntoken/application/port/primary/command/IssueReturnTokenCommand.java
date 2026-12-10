package com.warehouse.returntoken.application.port.primary.command;

import com.warehouse.deliveryprotection.identificator.DepartmentId;
import com.warehouse.deliveryprotection.identificator.ShipmentId;

public record IssueReturnTokenCommand(ShipmentId shipmentId, DepartmentId departmentId) {
}
