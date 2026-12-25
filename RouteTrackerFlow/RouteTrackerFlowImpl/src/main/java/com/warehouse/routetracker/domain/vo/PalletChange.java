package com.warehouse.routetracker.domain.vo;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.Objects;

import com.warehouse.routetracker.domain.enumeration.PalletStatus;
import com.warehouse.routetracker.domain.enumeration.RouteLogTargetType;
import com.warehouse.routetracker.domain.vo.identifier.DepartmentId;
import com.warehouse.routetracker.domain.vo.identifier.EventId;
import com.warehouse.routetracker.domain.vo.identifier.TenantId;
import com.warehouse.routetracker.domain.vo.identifier.UserId;

public record PalletChange(EventId eventId,
                           String eventType,
                           PalletStatus palletStatus,
                           LocalDateTime changedAt,
                           TenantId tenantId,
                           DepartmentId departmentId,
                           UserId userId,
                           String details) implements RouteLogChange {

    public PalletChange {
        Objects.requireNonNull(eventId, "eventId is required");
        Objects.requireNonNull(palletStatus, "palletStatus is required");
        changedAt = Objects.requireNonNull(changedAt, "changedAt is required").truncatedTo(ChronoUnit.MICROS);
    }

    @Override
    public RouteLogTargetType targetType() {
        return RouteLogTargetType.PALLET;
    }

    @Override
    public boolean isSameAs(final RouteLogChange other) {
        return eventId.equals(other.eventId());
    }
}
