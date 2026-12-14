package com.warehouse.logistics.application.port.primary;

import com.warehouse.logistics.application.port.primary.command.ShipmentHandoverRequest;
import com.warehouse.logistics.application.port.primary.result.ShipmentHandoverResponse;
import com.warehouse.logistics.application.port.secondary.DeliveryHandoverServicePort;

public class ShipmentHandoverPortImpl implements ShipmentHandoverPort {

    private final DeliveryHandoverServicePort deliveryHandoverServicePort;

    public ShipmentHandoverPortImpl(final DeliveryHandoverServicePort deliveryHandoverServicePort) {
        this.deliveryHandoverServicePort = deliveryHandoverServicePort;
    }

    @Override
    public ShipmentHandoverResponse handOver(final ShipmentHandoverRequest request) {
        return deliveryHandoverServicePort.handOver(request);
    }
}
