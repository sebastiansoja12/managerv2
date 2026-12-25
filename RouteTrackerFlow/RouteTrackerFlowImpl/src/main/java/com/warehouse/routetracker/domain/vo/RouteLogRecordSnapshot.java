package com.warehouse.routetracker.domain.vo;

import java.util.List;

import com.warehouse.routetracker.domain.vo.identifier.RouteLogRecordId;
import com.warehouse.routetracker.domain.vo.identifier.ShipmentId;

public record RouteLogRecordSnapshot(RouteLogRecordId id, ShipmentId shipmentId, List<RouteLogRecordDetail> routeLogRecordDetails) {
}
