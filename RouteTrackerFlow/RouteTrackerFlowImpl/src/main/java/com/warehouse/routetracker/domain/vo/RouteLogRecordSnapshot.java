package com.warehouse.routetracker.domain.vo;

import java.util.List;

import com.warehouse.routetracker.domain.vo.identifier.RouteLogRecordId;

public record RouteLogRecordSnapshot(RouteLogRecordId id, RouteLogTarget target, List<RouteLogRecordDetail> routeLogRecordDetails) {
}
