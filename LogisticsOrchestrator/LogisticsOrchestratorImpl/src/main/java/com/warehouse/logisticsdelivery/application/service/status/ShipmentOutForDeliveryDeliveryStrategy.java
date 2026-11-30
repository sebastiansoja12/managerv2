package com.warehouse.logisticsdelivery.application.service.status;

import com.warehouse.commonassets.enumeration.ShipmentStatus;
import com.warehouse.logisticsdelivery.application.port.primary.DeliveryPort;
import com.warehouse.logisticsdelivery.application.port.primary.command.ApplyShipmentStatusCommand;
import com.warehouse.logisticsdelivery.application.port.primary.command.SendDeliveryOutCommand;

import java.util.Set;

public class ShipmentOutForDeliveryDeliveryStrategy implements ShipmentStatusDeliveryStrategy {

    private final DeliveryPort deliveryPort;

    public ShipmentOutForDeliveryDeliveryStrategy(final DeliveryPort deliveryPort) {
        this.deliveryPort = deliveryPort;
    }

    @Override
    public Set<ShipmentStatus> supportedStatuses() {
        return Set.of(ShipmentStatus.OUT_FOR_DELIVERY);
    }

    @Override
    public void apply(final ApplyShipmentStatusCommand command) {
        deliveryPort.sendDeliveryOut(new SendDeliveryOutCommand(command.shipmentId(), command.userId()));
    }
}
