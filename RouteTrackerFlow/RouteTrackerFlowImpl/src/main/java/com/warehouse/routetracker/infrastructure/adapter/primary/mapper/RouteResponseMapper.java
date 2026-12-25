package com.warehouse.routetracker.infrastructure.adapter.primary.mapper;

import com.warehouse.routetracker.domain.enumeration.ShipmentStatus;
import com.warehouse.routetracker.domain.vo.RouteLogChange;
import com.warehouse.routetracker.domain.vo.RouteLogRecordDetail;
import com.warehouse.routetracker.domain.vo.RouteLogRecordSnapshot;
import com.warehouse.routetracker.domain.vo.ShipmentChange;
import com.warehouse.routetracker.infrastructure.adapter.primary.dto.DepartmentIdDto;
import com.warehouse.routetracker.infrastructure.adapter.primary.dto.FaultDescriptionDto;
import com.warehouse.routetracker.infrastructure.adapter.primary.dto.ProcessIdDto;
import com.warehouse.routetracker.infrastructure.adapter.primary.dto.ProcessTypeDto;
import com.warehouse.routetracker.infrastructure.adapter.primary.dto.ReturnCodeDto;
import com.warehouse.routetracker.infrastructure.adapter.primary.dto.RouteLogRecordDetailDto;
import com.warehouse.routetracker.infrastructure.adapter.primary.dto.RouteLogRecordDetailsDto;
import com.warehouse.routetracker.infrastructure.adapter.primary.dto.RouteLogRecordDto;
import com.warehouse.routetracker.infrastructure.adapter.primary.dto.ShipmentIdDto;
import com.warehouse.routetracker.infrastructure.adapter.primary.dto.ShipmentStatusDto;
import com.warehouse.routetracker.infrastructure.adapter.primary.dto.TerminalIdDto;
import com.warehouse.routetracker.infrastructure.adapter.primary.dto.UserIdDto;

public class RouteResponseMapper {

    public RouteLogRecordDto map(final RouteLogRecordSnapshot routeLogRecord) {
        return new RouteLogRecordDto(
                new ProcessIdDto(routeLogRecord.id().value()),
                new ShipmentIdDto(Long.valueOf(routeLogRecord.target().id())),
                new RouteLogRecordDetailsDto(routeLogRecord.routeLogRecordDetails().stream().map(this::map).toList()),
                new ReturnCodeDto(null),
                new FaultDescriptionDto(null));
    }

    private RouteLogRecordDetailDto map(final RouteLogRecordDetail detail) {
        final RouteLogChange change = detail.change();
        final ShipmentStatus shipmentStatus = switch (change) {
            case ShipmentChange shipmentChange -> shipmentChange.shipmentStatus();
        };
        return new RouteLogRecordDetailDto(
                detail.id().value(),
                new TerminalIdDto(null),
                null,
                change.userId() == null ? null : new UserIdDto(change.userId().value()),
                null,
                change.departmentId() == null ? null : new DepartmentIdDto(change.departmentId().value()),
                ShipmentStatusDto.valueOf(shipmentStatus.name()),
                change.eventType(),
                change.changedAt(),
                ProcessTypeDto.valueOf(detail.processType().name()),
                null);
    }
}
