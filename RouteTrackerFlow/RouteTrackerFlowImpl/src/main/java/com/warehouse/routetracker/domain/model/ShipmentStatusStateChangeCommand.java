package com.warehouse.routetracker.domain.model;

import com.warehouse.routetracker.domain.enumeration.ShipmentStatus;
import com.warehouse.routetracker.domain.vo.identifier.DepartmentId;
import com.warehouse.routetracker.domain.vo.identifier.TenantId;
import com.warehouse.routetracker.domain.vo.identifier.UserId;
import com.warehouse.routetracker.infrastructure.adapter.primary.api.ShipmentId;

import java.time.LocalDateTime;

public record ShipmentStatusStateChangeCommand(
        ShipmentId shipmentId,
        String eventType,
        ShipmentStatus shipmentStatus,
        LocalDateTime changedAt,
        TenantId tenantId,
        DepartmentId departmentId,
        UserId userId
) {
}
