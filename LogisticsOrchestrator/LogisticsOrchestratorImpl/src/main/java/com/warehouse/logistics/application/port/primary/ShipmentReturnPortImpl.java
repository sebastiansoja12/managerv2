package com.warehouse.logistics.application.port.primary;

import com.warehouse.logistics.application.port.primary.command.ShipmentReturnCommand;
import com.warehouse.logistics.application.port.primary.result.ShipmentReturnResult;
import com.warehouse.logistics.application.port.secondary.DeliveryReturnServicePort;
import com.warehouse.logistics.application.service.LogisticsService;

public class ShipmentReturnPortImpl implements ShipmentReturnPort {

    private final DeliveryReturnServicePort deliveryReturnServicePort;

    private final LogisticsService logisticsService;

    public ShipmentReturnPortImpl(final DeliveryReturnServicePort deliveryReturnServicePort,
                                final LogisticsService logisticsService) {
        this.deliveryReturnServicePort = deliveryReturnServicePort;
        this.logisticsService = logisticsService;
    }

    @Override
    public ShipmentReturnResult returnShipments(final ShipmentReturnCommand command) {
        final ShipmentReturnResult result = deliveryReturnServicePort.returnShipments(command);
        logisticsService.save(result.deliveryAttempts());
        return result;
    }
}
