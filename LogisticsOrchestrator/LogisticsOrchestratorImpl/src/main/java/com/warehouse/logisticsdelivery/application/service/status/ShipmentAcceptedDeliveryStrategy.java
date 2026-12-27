package com.warehouse.logisticsdelivery.application.service.status;

import com.warehouse.commonassets.enumeration.ShipmentStatus;
import com.warehouse.logisticsdelivery.application.port.primary.DeliveryPort;
import com.warehouse.logisticsdelivery.application.port.primary.command.AcceptDeliveryCommand;
import com.warehouse.logisticsdelivery.application.port.primary.command.ApplyShipmentStatusCommand;

import java.util.Set;

public class ShipmentAcceptedDeliveryStrategy implements ShipmentStatusDeliveryStrategy {

    private final DeliveryPort deliveryPort;

    public ShipmentAcceptedDeliveryStrategy(final DeliveryPort deliveryPort) {
        this.deliveryPort = deliveryPort;
    }

    @Override
    public Set<ShipmentStatus> supportedStatuses() {
        return Set.of(ShipmentStatus.ACCEPTED);
    }

    @Override
    public void apply(final ApplyShipmentStatusCommand command) {
        deliveryPort.acceptDelivery(new AcceptDeliveryCommand(command.shipmentId(), command.userId(),
                command.departmentId(), command.supplierId()));
    }
}
