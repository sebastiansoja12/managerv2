package com.warehouse.routetracker.infrastructure.adapter.secondary.mapper;

import java.util.UUID;

import com.warehouse.routetracker.domain.enumeration.RouteLogTargetType;
import com.warehouse.routetracker.domain.enumeration.ShipmentStatus;
import com.warehouse.routetracker.domain.model.RouteLogRecord;
import com.warehouse.routetracker.domain.vo.RouteLogChange;
import com.warehouse.routetracker.domain.vo.RouteLogRecordDetail;
import com.warehouse.routetracker.domain.vo.RouteLogRecordSnapshot;
import com.warehouse.routetracker.domain.vo.RouteLogTarget;
import com.warehouse.routetracker.domain.vo.ShipmentChange;
import com.warehouse.routetracker.domain.vo.identifier.DepartmentId;
import com.warehouse.routetracker.domain.vo.identifier.EventId;
import com.warehouse.routetracker.domain.vo.identifier.RouteLogRecordDetailId;
import com.warehouse.routetracker.domain.vo.identifier.RouteLogRecordId;
import com.warehouse.routetracker.domain.vo.identifier.TenantId;
import com.warehouse.routetracker.domain.vo.identifier.UserId;
import com.warehouse.routetracker.infrastructure.adapter.secondary.entity.RouteLogRecordEntity;
import com.warehouse.routetracker.infrastructure.adapter.secondary.entity.RouteLogRecordDetailEntity;
import com.warehouse.routetracker.infrastructure.adapter.secondary.entity.enumeration.ProcessType;

public class RouteLogPersistenceMapper {

    public RouteLogRecord toDomain(final RouteLogRecordEntity entity) {
        return RouteLogRecord.rehydrate(
                new RouteLogRecordId(UUID.fromString(entity.getId().value())),
                new RouteLogTarget(RouteLogTargetType.valueOf(entity.getTargetType().name()), entity.getTargetId()),
                entity.getRouteLogRecordDetails().stream().map(this::toDetail).toList());
    }

    public RouteLogRecordEntity toEntity(final RouteLogRecord routeLogRecord) {
        final RouteLogRecordSnapshot snapshot = routeLogRecord.snapshot();
        final RouteLogRecordEntity entity = new RouteLogRecordEntity(
                new com.warehouse.routetracker.infrastructure.adapter.secondary.entity.RouteLogRecordId(snapshot.id().value().toString()),
                com.warehouse.routetracker.infrastructure.adapter.secondary.entity.enumeration.RouteLogTargetType.valueOf(
                        snapshot.target().type().name()),
                snapshot.target().id());
        snapshot.routeLogRecordDetails().forEach(detail -> entity.addRouteLogRecordDetail(toDetailEntity(detail, entity.getId())));
        return entity;
    }

    private RouteLogRecordDetail toDetail(final RouteLogRecordDetailEntity entity) {
        return new RouteLogRecordDetail(new RouteLogRecordDetailId(entity.getId().value()), new ShipmentChange(
                entity.getEventId() == null ? null : new EventId(UUID.fromString(entity.getEventId())),
                entity.getDescription(),
                ShipmentStatus.valueOf(entity.getShipmentStatus().name()),
                entity.getCreated(),
                entity.getTenantId() == null ? null : new TenantId(entity.getTenantId().value()),
                entity.getDepartmentId() == null ? null : new DepartmentId(entity.getDepartmentId().value()),
                entity.getUserId() == null ? null : new UserId(entity.getUserId().value())));
    }

    private RouteLogRecordDetailEntity toDetailEntity(
            final RouteLogRecordDetail detail,
            final com.warehouse.routetracker.infrastructure.adapter.secondary.entity.RouteLogRecordId routeLogRecordId) {
        final RouteLogChange change = detail.change();
        final ShipmentStatus shipmentStatus = switch (change) {
            case ShipmentChange shipmentChange -> shipmentChange.shipmentStatus();
        };
        return new RouteLogRecordDetailEntity(
                new com.warehouse.routetracker.infrastructure.adapter.secondary.entity.RouteLogRecordDetailId(detail.id().value()),
                routeLogRecordId,
                change.eventId() == null ? null : change.eventId().value().toString(),
                change.eventType(),
                com.warehouse.routetracker.infrastructure.adapter.secondary.enumeration.ShipmentStatus.valueOf(
                        shipmentStatus.name()),
                ProcessType.valueOf(detail.processType().name()),
                change.changedAt(),
                change.tenantId() == null ? null
                        : new com.warehouse.routetracker.infrastructure.adapter.secondary.entity.TenantId(change.tenantId().value()),
                change.departmentId() == null ? null
                        : new com.warehouse.routetracker.infrastructure.adapter.secondary.entity.DepartmentId(change.departmentId().value()),
                change.userId() == null ? null
                        : new com.warehouse.routetracker.infrastructure.adapter.secondary.entity.UserId(change.userId().value()));
    }
}
