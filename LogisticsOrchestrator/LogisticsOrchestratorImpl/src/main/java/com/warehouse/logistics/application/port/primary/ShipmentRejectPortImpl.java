package com.warehouse.logistics.application.port.primary;

import com.warehouse.logistics.application.port.primary.command.DeliveryRejectRequest;
import com.warehouse.logistics.application.port.primary.result.DeliveryRejectResponse;
import com.warehouse.logistics.application.port.secondary.DeliveryRejectServicePort;

public class ShipmentRejectPortImpl implements ShipmentRejectPort {

    private final DeliveryRejectServicePort deliveryRejectServicePort;

    public ShipmentRejectPortImpl(final DeliveryRejectServicePort deliveryRejectServicePort) {
        this.deliveryRejectServicePort = deliveryRejectServicePort;
    }

    @Override
    public DeliveryRejectResponse reject(final DeliveryRejectRequest deliveryRejectRequest) {
        return deliveryRejectServicePort.reject(deliveryRejectRequest);
    }
}
