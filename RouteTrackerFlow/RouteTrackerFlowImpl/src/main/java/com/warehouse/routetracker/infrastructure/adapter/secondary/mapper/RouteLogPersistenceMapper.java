package com.warehouse.routetracker.infrastructure.adapter.secondary.mapper;

import java.util.UUID;

import com.warehouse.routetracker.domain.enumeration.ShipmentStatus;
import com.warehouse.routetracker.domain.model.RouteLog;
import com.warehouse.routetracker.domain.vo.RouteLogEntry;
import com.warehouse.routetracker.domain.vo.RouteLogSnapshot;
import com.warehouse.routetracker.domain.vo.ShipmentChange;
import com.warehouse.routetracker.domain.vo.identifier.DepartmentId;
import com.warehouse.routetracker.domain.vo.identifier.EventId;
import com.warehouse.routetracker.domain.vo.identifier.RouteLogEntryId;
import com.warehouse.routetracker.domain.vo.identifier.RouteLogId;
import com.warehouse.routetracker.domain.vo.identifier.ShipmentId;
import com.warehouse.routetracker.domain.vo.identifier.TenantId;
import com.warehouse.routetracker.domain.vo.identifier.UserId;
import com.warehouse.routetracker.infrastructure.adapter.secondary.entity.RouteLogEntity;
import com.warehouse.routetracker.infrastructure.adapter.secondary.entity.RouteLogEntryEntity;
import com.warehouse.routetracker.infrastructure.adapter.secondary.entity.enumeration.ProcessType;

public class RouteLogPersistenceMapper {

    public RouteLog toDomain(final RouteLogEntity entity) {
        return RouteLog.rehydrate(
                new RouteLogId(UUID.fromString(entity.getId().value())),
                new ShipmentId(entity.getShipmentId().value()),
                entity.getEntries().stream().map(this::toEntry).toList());
    }

    public RouteLogEntity toEntity(final RouteLog routeLog) {
        final RouteLogSnapshot snapshot = routeLog.snapshot();
        final RouteLogEntity entity = new RouteLogEntity(
                new com.warehouse.routetracker.infrastructure.adapter.secondary.entity.RouteLogId(snapshot.id().value().toString()),
                new com.warehouse.routetracker.infrastructure.adapter.secondary.entity.ShipmentId(snapshot.shipmentId().value()));
        snapshot.entries().forEach(entry -> entity.addEntry(toEntryEntity(entry, entity.getId())));
        return entity;
    }

    private RouteLogEntry toEntry(final RouteLogEntryEntity entity) {
        return new RouteLogEntry(new RouteLogEntryId(entity.getId().value()), new ShipmentChange(
                entity.getEventId() == null ? null : new EventId(UUID.fromString(entity.getEventId())),
                entity.getEventType(),
                ShipmentStatus.valueOf(entity.getShipmentStatus().name()),
                entity.getChangedAt(),
                entity.getTenantId() == null ? null : new TenantId(entity.getTenantId().value()),
                entity.getDepartmentId() == null ? null : new DepartmentId(entity.getDepartmentId().value()),
                entity.getUserId() == null ? null : new UserId(entity.getUserId().value())));
    }

    private RouteLogEntryEntity toEntryEntity(final RouteLogEntry entry,
                                              final com.warehouse.routetracker.infrastructure.adapter.secondary.entity.RouteLogId routeLogId) {
        final ShipmentChange change = entry.change();
        return new RouteLogEntryEntity(
                new com.warehouse.routetracker.infrastructure.adapter.secondary.entity.RouteLogEntryId(entry.id().value()),
                routeLogId,
                change.eventId() == null ? null : change.eventId().value().toString(),
                change.eventType(),
                com.warehouse.routetracker.infrastructure.adapter.secondary.enumeration.ShipmentStatus.valueOf(
                        change.shipmentStatus().name()),
                ProcessType.valueOf(entry.processType().name()),
                change.changedAt(),
                change.tenantId() == null ? null
                        : new com.warehouse.routetracker.infrastructure.adapter.secondary.entity.TenantId(change.tenantId().value()),
                change.departmentId() == null ? null
                        : new com.warehouse.routetracker.infrastructure.adapter.secondary.entity.DepartmentId(change.departmentId().value()),
                change.userId() == null ? null
                        : new com.warehouse.routetracker.infrastructure.adapter.secondary.entity.UserId(change.userId().value()));
    }
}
