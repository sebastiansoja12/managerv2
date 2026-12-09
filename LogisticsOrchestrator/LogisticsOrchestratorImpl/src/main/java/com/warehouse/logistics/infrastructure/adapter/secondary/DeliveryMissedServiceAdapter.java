package com.warehouse.logistics.infrastructure.adapter.secondary;

import com.warehouse.deliverymissed.DeliveryMissedService;
import com.warehouse.logistics.application.port.primary.command.ShipmentMissedCommand;
import com.warehouse.logistics.application.port.secondary.DeliveryMissedServicePort;
import com.warehouse.logistics.infrastructure.adapter.secondary.mapper.DeliveryMissedDtoMapper;

public class DeliveryMissedServiceAdapter implements DeliveryMissedServicePort {

    private final DeliveryMissedService deliveryMissedService;

    private final DeliveryMissedDtoMapper deliveryMissedDtoMapper;

    public DeliveryMissedServiceAdapter(final DeliveryMissedService deliveryMissedService,
                                        final DeliveryMissedDtoMapper deliveryMissedDtoMapper) {
        this.deliveryMissedService = deliveryMissedService;
        this.deliveryMissedDtoMapper = deliveryMissedDtoMapper;
    }

    @Override
    public void reportMissed(final ShipmentMissedCommand command) {
        deliveryMissedService.processDeliveryMiss(deliveryMissedDtoMapper.map(command));
    }
}
