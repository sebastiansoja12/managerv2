package com.warehouse.logistics.application.port.secondary;

import com.warehouse.logistics.application.port.primary.command.ShipmentMissedCommand;

public interface DeliveryMissedServicePort {

    void reportMissed(ShipmentMissedCommand command);
}
