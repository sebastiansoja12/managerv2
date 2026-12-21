package com.warehouse.process.application.port.primary.command;

import com.warehouse.commonassets.identificator.ProcessId;
import com.warehouse.process.domain.vo.ShipmentUpdated;

public record RegisterShipmentUpdateCommand(ProcessId processId, ShipmentUpdated shipmentUpdated) {
}
