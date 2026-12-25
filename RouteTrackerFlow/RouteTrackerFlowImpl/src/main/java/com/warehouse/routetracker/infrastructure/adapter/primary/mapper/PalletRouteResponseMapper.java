package com.warehouse.routetracker.infrastructure.adapter.primary.mapper;

import com.warehouse.routetracker.domain.vo.PalletChange;
import com.warehouse.routetracker.domain.vo.RouteLogRecordDetail;
import com.warehouse.routetracker.domain.vo.RouteLogRecordSnapshot;
import com.warehouse.routetracker.infrastructure.adapter.primary.dto.DepartmentIdDto;
import com.warehouse.routetracker.infrastructure.adapter.primary.dto.PalletIdDto;
import com.warehouse.routetracker.infrastructure.adapter.primary.dto.PalletRouteLogRecordDetailDto;
import com.warehouse.routetracker.infrastructure.adapter.primary.dto.PalletRouteLogRecordDto;
import com.warehouse.routetracker.infrastructure.adapter.primary.dto.PalletStatusDto;
import com.warehouse.routetracker.infrastructure.adapter.primary.dto.ProcessIdDto;
import com.warehouse.routetracker.infrastructure.adapter.primary.dto.UserIdDto;

public class PalletRouteResponseMapper {

    public PalletRouteLogRecordDto map(final RouteLogRecordSnapshot routeLogRecord) {
        return new PalletRouteLogRecordDto(
                new ProcessIdDto(routeLogRecord.id().value()),
                new PalletIdDto(routeLogRecord.target().id()),
                routeLogRecord.routeLogRecordDetails().stream().map(this::map).toList());
    }

    private PalletRouteLogRecordDetailDto map(final RouteLogRecordDetail detail) {
        final PalletChange change = (PalletChange) detail.change();
        return new PalletRouteLogRecordDetailDto(
                detail.id().value(),
                change.eventType(),
                PalletStatusDto.valueOf(change.palletStatus().name()),
                change.details(),
                change.userId() == null ? null : new UserIdDto(change.userId().value()),
                change.departmentId() == null ? null : new DepartmentIdDto(change.departmentId().value()),
                change.changedAt());
    }
}
