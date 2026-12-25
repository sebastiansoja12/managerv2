package com.warehouse.routetracker.domain.vo;

import java.time.LocalDateTime;

import com.warehouse.routetracker.domain.enumeration.ProcessType;
import com.warehouse.routetracker.domain.enumeration.RouteLogTargetType;
import com.warehouse.routetracker.domain.vo.identifier.DepartmentId;
import com.warehouse.routetracker.domain.vo.identifier.EventId;
import com.warehouse.routetracker.domain.vo.identifier.TenantId;
import com.warehouse.routetracker.domain.vo.identifier.UserId;

public sealed interface RouteLogChange permits ShipmentChange {

    EventId eventId();

    String eventType();

    LocalDateTime changedAt();

    TenantId tenantId();

    DepartmentId departmentId();

    UserId userId();

    RouteLogTargetType targetType();

    ProcessType processType();

    boolean isSameAs(final RouteLogChange other);
}
