package com.warehouse.process.application.port.primary.command;

import com.warehouse.commonassets.identificator.ProcessId;
import com.warehouse.process.domain.vo.ShipmentRejected;

public record RecordShipmentRejectionCommand(ProcessId processId, ShipmentRejected shipmentRejected) {
}
