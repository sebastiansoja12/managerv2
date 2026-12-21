package com.warehouse.logistics.application.port.primary;

import com.warehouse.logistics.application.port.primary.command.ShipmentMissedCommand;
import com.warehouse.logistics.application.port.primary.result.ShipmentMissedResult;
import com.warehouse.logistics.application.port.secondary.DeliveryMissedServicePort;

public class ShipmentMissedPortImpl implements ShipmentMissedPort {

    private final DeliveryMissedServicePort deliveryMissedServicePort;

    public ShipmentMissedPortImpl(final DeliveryMissedServicePort deliveryMissedServicePort) {
        this.deliveryMissedServicePort = deliveryMissedServicePort;
    }

    @Override
    public ShipmentMissedResult reportMissed(final ShipmentMissedCommand command) {
        return deliveryMissedServicePort.reportMissed(command);
    }
}
