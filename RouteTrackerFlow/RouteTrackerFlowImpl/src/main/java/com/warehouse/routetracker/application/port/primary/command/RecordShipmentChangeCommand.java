package com.warehouse.routetracker.application.port.primary.command;

import com.warehouse.routetracker.domain.vo.ShipmentChange;
import com.warehouse.routetracker.domain.vo.identifier.ShipmentId;

public record RecordShipmentChangeCommand(ShipmentId shipmentId, ShipmentChange change) {
}
