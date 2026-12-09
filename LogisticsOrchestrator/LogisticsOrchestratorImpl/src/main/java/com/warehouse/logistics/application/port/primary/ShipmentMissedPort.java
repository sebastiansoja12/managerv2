package com.warehouse.logistics.application.port.primary;

import com.warehouse.logistics.application.port.primary.command.ShipmentMissedCommand;

public interface ShipmentMissedPort {

    void reportMissed(ShipmentMissedCommand command);
}
