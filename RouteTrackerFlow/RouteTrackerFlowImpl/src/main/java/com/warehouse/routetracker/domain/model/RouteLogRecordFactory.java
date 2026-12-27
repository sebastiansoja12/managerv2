package com.warehouse.routetracker.domain.model;

import java.util.List;

import com.warehouse.routetracker.domain.vo.RouteLogTarget;
import com.warehouse.routetracker.domain.vo.identifier.RouteLogRecordId;
import com.warehouse.routetracker.domain.vo.identifier.TenantId;

public class RouteLogRecordFactory {

    public RouteLogRecord open(final TenantId tenantId, final RouteLogTarget target) {
        return new RouteLogRecord(RouteLogRecordId.nextId(), tenantId, target, List.of());
    }
}
