package com.warehouse.routetracker.domain.model;

import java.util.List;

import com.warehouse.routetracker.domain.vo.RouteLogTarget;
import com.warehouse.routetracker.domain.vo.identifier.RouteLogRecordId;

public class RouteLogRecordFactory {

    public RouteLogRecord open(final RouteLogTarget target) {
        return new RouteLogRecord(RouteLogRecordId.nextId(), target, List.of());
    }
}
