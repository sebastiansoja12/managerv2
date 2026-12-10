package com.warehouse.logistics.infrastructure.adapter.secondary;

import com.warehouse.deliveryreturn.infrastructure.api.DeliveryReturnService;
import com.warehouse.logistics.application.port.primary.command.ShipmentReturnCommand;
import com.warehouse.logistics.application.port.primary.result.ShipmentReturnResult;
import com.warehouse.logistics.application.port.secondary.DeliveryReturnServicePort;
import com.warehouse.logistics.infrastructure.adapter.secondary.mapper.DeliveryReturnDtoMapper;

public class DeliveryReturnServiceAdapter implements DeliveryReturnServicePort {

    private final DeliveryReturnService deliveryReturnService;

    private final DeliveryReturnDtoMapper deliveryReturnDtoMapper;

    public DeliveryReturnServiceAdapter(final DeliveryReturnService deliveryReturnService,
                                      final DeliveryReturnDtoMapper deliveryReturnDtoMapper) {
        this.deliveryReturnService = deliveryReturnService;
        this.deliveryReturnDtoMapper = deliveryReturnDtoMapper;
    }

    @Override
    public ShipmentReturnResult returnShipments(final ShipmentReturnCommand command) {
        return deliveryReturnDtoMapper.map(deliveryReturnService.processDeliveryReturn(deliveryReturnDtoMapper.map(command)));
    }
}
