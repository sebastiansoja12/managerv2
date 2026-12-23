package com.warehouse.returning.infrastructure.adapter.secondary.api;

import java.time.Instant;
import com.warehouse.commonassets.identificator.DepartmentId;
import com.warehouse.commonassets.identificator.TenantId;

public record ReturnPackageApi(
        ReturnIdDto returnPackageId,
        ShipmentIdDto shipmentId,
        ShipmentIdDto returnShipmentId,
        String reason,
        String returnStatus,
        ReturnTokenApi returnToken,
        DepartmentId assignedDepartmentId,
        DepartmentId returnedDepartmentId,
        UserIdApi assignedTo,
        UserIdApi processedBy,
        ReasonCodeApi reasonCode,
        TenantId operatorId,
        Instant createdAt,
        Instant updatedAt) {
}
