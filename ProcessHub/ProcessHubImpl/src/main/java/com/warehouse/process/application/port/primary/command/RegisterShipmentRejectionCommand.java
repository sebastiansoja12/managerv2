package com.warehouse.process.application.port.primary.command;

import com.warehouse.commonassets.identificator.ProcessId;
import com.warehouse.process.domain.vo.ShipmentRejected;

public record RegisterShipmentRejectionCommand(ProcessId processId, ShipmentRejected shipmentRejected) {
}
