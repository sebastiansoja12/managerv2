package com.warehouse.routetracker.application.port.primary.command;

import com.warehouse.routetracker.domain.vo.ShipmentChange;
import com.warehouse.routetracker.domain.vo.identifier.ShipmentId;

public record ShipmentStatusStateChangeCommand(ShipmentId shipmentId, ShipmentChange change) {
}
