package com.warehouse.logistics.application.port.primary;

import com.warehouse.logistics.application.port.primary.command.ShipmentRejectCommand;
import com.warehouse.logistics.application.port.primary.result.ShipmentRejectResult;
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
    public ShipmentRejectResult reject(final ShipmentRejectCommand command) {
        final ShipmentRejectResult result = deliveryRejectServicePort.reject(command);
        logisticsService.save(result.deliveryAttempts());
        return result;
    }
}
