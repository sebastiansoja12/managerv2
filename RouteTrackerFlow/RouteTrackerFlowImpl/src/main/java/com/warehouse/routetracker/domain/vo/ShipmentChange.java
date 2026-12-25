package com.warehouse.routetracker.domain.vo;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.Objects;

import com.warehouse.routetracker.domain.enumeration.ShipmentStatus;
import com.warehouse.routetracker.domain.vo.identifier.DepartmentId;
import com.warehouse.routetracker.domain.vo.identifier.EventId;
import com.warehouse.routetracker.domain.vo.identifier.TenantId;
import com.warehouse.routetracker.domain.vo.identifier.UserId;

public record ShipmentChange(EventId eventId,
                             String eventType,
                             ShipmentStatus shipmentStatus,
                             LocalDateTime changedAt,
                             TenantId tenantId,
                             DepartmentId departmentId,
                             UserId userId) {

    public ShipmentChange {
        Objects.requireNonNull(shipmentStatus, "shipmentStatus is required");
        changedAt = Objects.requireNonNull(changedAt, "changedAt is required").truncatedTo(ChronoUnit.MICROS);
    }

    public boolean isSameAs(final ShipmentChange other) {
        return eventId != null && eventId.equals(other.eventId)
                || Objects.equals(eventType, other.eventType)
                && shipmentStatus == other.shipmentStatus
                && changedAt.equals(other.changedAt);
    }
}
