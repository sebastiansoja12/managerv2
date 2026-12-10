package com.warehouse.returning.domain.vo;

public record ReturnLookupQuery(ShipmentId scannedShipmentId, ReturnToken returnToken, DeviceId deviceId,
                                DepartmentId departmentId, OperatorId operatorId) {
}
