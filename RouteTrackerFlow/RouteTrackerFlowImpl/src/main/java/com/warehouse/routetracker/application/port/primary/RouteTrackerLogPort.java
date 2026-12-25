package com.warehouse.routetracker.application.port.primary;

import com.warehouse.routetracker.application.port.primary.command.RouteLogStateChangeCommand;
import com.warehouse.routetracker.domain.vo.RouteLogRecordSnapshot;
import com.warehouse.routetracker.domain.vo.identifier.ShipmentId;

public interface RouteTrackerLogPort {

    void createOrChangeState(final RouteLogStateChangeCommand command);

    RouteLogRecordSnapshot find(final ShipmentId shipmentId);
}
