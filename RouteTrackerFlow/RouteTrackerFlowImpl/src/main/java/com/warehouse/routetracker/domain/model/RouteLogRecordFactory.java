package com.warehouse.routetracker.domain.model;

import java.util.List;

import com.warehouse.routetracker.domain.vo.identifier.RouteLogRecordId;
import com.warehouse.routetracker.domain.vo.identifier.ShipmentId;

public class RouteLogRecordFactory {

    public RouteLogRecord open(final ShipmentId shipmentId) {
        return new RouteLogRecord(RouteLogRecordId.nextId(), shipmentId, List.of());
    }
}
