package com.warehouse.routetracker.application.port.primary;

import com.warehouse.routetracker.application.port.primary.command.RecordShipmentChangeCommand;
import com.warehouse.routetracker.domain.vo.RouteLogSnapshot;
import com.warehouse.routetracker.domain.vo.identifier.ShipmentId;

public interface RouteLogPort {

    void record(final RecordShipmentChangeCommand command);

    RouteLogSnapshot find(final ShipmentId shipmentId);
}
