package com.warehouse.routetracker.infrastructure.adapter.secondary.mapper;

import java.util.UUID;

import com.warehouse.routetracker.domain.enumeration.PalletStatus;
import com.warehouse.routetracker.domain.enumeration.RouteLogTargetType;
import com.warehouse.routetracker.domain.enumeration.ShipmentStatus;
import com.warehouse.routetracker.domain.model.RouteLogRecord;
import com.warehouse.routetracker.domain.vo.PalletChange;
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
        final RouteLogTarget target = new RouteLogTarget(
                RouteLogTargetType.valueOf(entity.getTargetType().name()), entity.getTargetId());
        return RouteLogRecord.rehydrate(
                new RouteLogRecordId(UUID.fromString(entity.getId().value())),
                new TenantId(entity.getTenantId().value()),
                target,
                entity.getRouteLogRecordDetails().stream()
                        .map(detail -> new RouteLogRecordDetail(new RouteLogRecordDetailId(detail.getId().value()),
                                toChange(target, detail)))
                        .toList());
    }

    public RouteLogRecordEntity toEntity(final RouteLogRecord routeLogRecord) {
        final RouteLogRecordSnapshot snapshot = routeLogRecord.snapshot();
        final RouteLogRecordEntity entity = new RouteLogRecordEntity(
                new com.warehouse.routetracker.infrastructure.adapter.secondary.entity.RouteLogRecordId(snapshot.id().value().toString()),
                new com.warehouse.routetracker.infrastructure.adapter.secondary.entity.TenantId(snapshot.tenantId().value()),
                com.warehouse.routetracker.infrastructure.adapter.secondary.entity.enumeration.RouteLogTargetType.valueOf(
                        snapshot.target().type().name()),
                snapshot.target().id());
        snapshot.routeLogRecordDetails().forEach(detail -> entity.addRouteLogRecordDetail(toDetailEntity(detail, entity.getId())));
        return entity;
    }

    private RouteLogChange toChange(final RouteLogTarget target, final RouteLogRecordDetailEntity entity) {
        final EventId eventId = entity.getEventId() == null ? null : new EventId(UUID.fromString(entity.getEventId()));
        final TenantId tenantId = entity.getTenantId() == null ? null : new TenantId(entity.getTenantId().value());
        final DepartmentId departmentId = entity.getDepartmentId() == null ? null
                : new DepartmentId(entity.getDepartmentId().value());
        final UserId userId = entity.getUserId() == null ? null : new UserId(entity.getUserId().value());
        return switch (target.type()) {
            case SHIPMENT -> new ShipmentChange(eventId, entity.getDescription(),
                    ShipmentStatus.valueOf(entity.getShipmentStatus().name()), entity.getCreated(),
                    tenantId, departmentId, userId);
            case PALLET -> new PalletChange(eventId, entity.getDescription(),
                    PalletStatus.valueOf(entity.getPalletStatus().name()), entity.getCreated(),
                    tenantId, departmentId, userId, entity.getChangeDetails());
        };
    }

    private RouteLogRecordDetailEntity toDetailEntity(
            final RouteLogRecordDetail detail,
            final com.warehouse.routetracker.infrastructure.adapter.secondary.entity.RouteLogRecordId routeLogRecordId) {
        return switch (detail.change()) {
            case ShipmentChange change -> toDetailEntity(detail, routeLogRecordId,
                    com.warehouse.routetracker.infrastructure.adapter.secondary.enumeration.ShipmentStatus.valueOf(
                            change.shipmentStatus().name()),
                    ProcessType.valueOf(change.processType().name()), null, null);
            case PalletChange change -> toDetailEntity(detail, routeLogRecordId, null, null,
                    com.warehouse.routetracker.infrastructure.adapter.secondary.entity.enumeration.PalletStatus.valueOf(
                            change.palletStatus().name()),
                    change.details());
        };
    }

    private RouteLogRecordDetailEntity toDetailEntity(
            final RouteLogRecordDetail detail,
            final com.warehouse.routetracker.infrastructure.adapter.secondary.entity.RouteLogRecordId routeLogRecordId,
            final com.warehouse.routetracker.infrastructure.adapter.secondary.enumeration.ShipmentStatus shipmentStatus,
            final ProcessType processType,
            final com.warehouse.routetracker.infrastructure.adapter.secondary.entity.enumeration.PalletStatus palletStatus,
            final String changeDetails) {
        final RouteLogChange change = detail.change();
        return new RouteLogRecordDetailEntity(
                new com.warehouse.routetracker.infrastructure.adapter.secondary.entity.RouteLogRecordDetailId(detail.id().value()),
                routeLogRecordId,
                change.eventId() == null ? null : change.eventId().value().toString(),
                change.eventType(),
                shipmentStatus,
                processType,
                palletStatus,
                changeDetails,
                change.changedAt(),
                change.tenantId() == null ? null
                        : new com.warehouse.routetracker.infrastructure.adapter.secondary.entity.TenantId(change.tenantId().value()),
                change.departmentId() == null ? null
                        : new com.warehouse.routetracker.infrastructure.adapter.secondary.entity.DepartmentId(change.departmentId().value()),
                change.userId() == null ? null
                        : new com.warehouse.routetracker.infrastructure.adapter.secondary.entity.UserId(change.userId().value()));
    }
}
