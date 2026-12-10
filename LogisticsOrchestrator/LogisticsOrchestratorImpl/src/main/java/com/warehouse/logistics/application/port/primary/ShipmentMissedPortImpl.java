package com.warehouse.logistics.application.port.primary;

import com.warehouse.logistics.application.port.primary.command.ShipmentMissedCommand;
import com.warehouse.logistics.application.port.secondary.DeliveryMissedServicePort;

public class ShipmentMissedPortImpl implements ShipmentMissedPort {

    private final DeliveryMissedServicePort deliveryMissedServicePort;

    public ShipmentMissedPortImpl(final DeliveryMissedServicePort deliveryMissedServicePort) {
        this.deliveryMissedServicePort = deliveryMissedServicePort;
    }

    @Override
    public void reportMissed(final ShipmentMissedCommand command) {
        deliveryMissedServicePort.reportMissed(command);
    }
}
