package com.warehouse.routetracker.domain.vo;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.Objects;

import com.warehouse.routetracker.domain.enumeration.ProcessType;
import com.warehouse.routetracker.domain.enumeration.RouteLogTargetType;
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
                             UserId userId) implements RouteLogChange {

    public ShipmentChange {
        Objects.requireNonNull(shipmentStatus, "shipmentStatus is required");
        changedAt = Objects.requireNonNull(changedAt, "changedAt is required").truncatedTo(ChronoUnit.MICROS);
    }

    @Override
    public RouteLogTargetType targetType() {
        return RouteLogTargetType.SHIPMENT;
    }

    @Override
    public ProcessType processType() {
        return switch (shipmentStatus) {
            case PLANNED, CREATED, PREPARED, ACCEPTED -> ProcessType.CREATED;
            case REROUTE -> ProcessType.REROUTE;
            case COLLECTED, SENT, OUT_FOR_DELIVERY, HANDOVER, DELIVERY, LOST -> ProcessType.ROUTE;
            case UNDELIVERABLE -> ProcessType.MISS;
            case RETURN -> ProcessType.RETURN;
            case REDIRECT -> ProcessType.REDIRECT;
            case CANCELED -> ProcessType.CANCELED;
        };
    }

    @Override
    public boolean isSameAs(final RouteLogChange other) {
        return eventId != null && eventId.equals(other.eventId())
                || other instanceof ShipmentChange shipmentChange
                && Objects.equals(eventType, shipmentChange.eventType)
                && shipmentStatus == shipmentChange.shipmentStatus
                && changedAt.equals(shipmentChange.changedAt);
    }
}
