package com.warehouse.routetracker.domain.model;

import java.util.List;

import com.warehouse.routetracker.domain.vo.identifier.RouteLogId;
import com.warehouse.routetracker.domain.vo.identifier.ShipmentId;

public class RouteLogFactory {

    public RouteLog open(final ShipmentId shipmentId) {
        return new RouteLog(RouteLogId.nextId(), shipmentId, List.of());
    }
}
