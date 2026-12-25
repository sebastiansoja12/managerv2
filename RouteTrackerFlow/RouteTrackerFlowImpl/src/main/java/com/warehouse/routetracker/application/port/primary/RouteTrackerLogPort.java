package com.warehouse.routetracker.application.port.primary;

import com.warehouse.routetracker.application.port.primary.command.ShipmentStatusStateChangeCommand;
import com.warehouse.routetracker.domain.vo.RouteLogRecordSnapshot;
import com.warehouse.routetracker.domain.vo.identifier.ShipmentId;

public interface RouteTrackerLogPort {

    void createOrChangeShipmentState(final ShipmentStatusStateChangeCommand command);

    RouteLogRecordSnapshot find(final ShipmentId shipmentId);
}
