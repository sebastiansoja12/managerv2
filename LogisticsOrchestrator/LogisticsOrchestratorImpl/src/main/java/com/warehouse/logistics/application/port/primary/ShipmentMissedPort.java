package com.warehouse.logistics.application.port.primary;

import com.warehouse.logistics.application.port.primary.command.ShipmentMissedCommand;
import com.warehouse.logistics.application.port.primary.result.ShipmentMissedResult;

public interface ShipmentMissedPort {

    ShipmentMissedResult reportMissed(final ShipmentMissedCommand command);
}
