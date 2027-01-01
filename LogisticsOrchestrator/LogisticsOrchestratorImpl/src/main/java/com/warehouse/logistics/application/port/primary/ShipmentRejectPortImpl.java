package com.warehouse.logistics.application.port.primary;

import com.warehouse.logistics.application.port.primary.command.DeliveryRejectRequest;
import com.warehouse.logistics.application.port.primary.result.DeliveryRejectResponse;
import com.warehouse.logistics.application.port.secondary.DeliveryRejectServicePort;
import com.warehouse.logistics.application.service.LogisticsService;

public class ShipmentRejectPortImpl implements ShipmentRejectPort {

    private final DeliveryRejectServicePort deliveryRejectServicePort;

    private final LogisticsService logisticsService;

    public ShipmentRejectPortImpl(final DeliveryRejectServicePort deliveryRejectServicePort,
                                final LogisticsService logisticsService) {
        this.deliveryRejectServicePort = deliveryRejectServicePort;
        this.logisticsService = logisticsService;
    }

    @Override
    public DeliveryRejectResponse reject(final DeliveryRejectRequest deliveryRejectRequest) {
        final DeliveryRejectResponse result = deliveryRejectServicePort.reject(deliveryRejectRequest);
        logisticsService.save(result.deliveryAttempts());
        return result;
    }
}
