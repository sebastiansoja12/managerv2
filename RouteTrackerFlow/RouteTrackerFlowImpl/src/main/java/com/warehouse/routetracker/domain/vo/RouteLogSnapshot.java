package com.warehouse.routetracker.domain.vo;

import java.util.List;

import com.warehouse.routetracker.domain.vo.identifier.RouteLogId;
import com.warehouse.routetracker.domain.vo.identifier.ShipmentId;

public record RouteLogSnapshot(RouteLogId id, ShipmentId shipmentId, List<RouteLogEntry> entries) {
}
