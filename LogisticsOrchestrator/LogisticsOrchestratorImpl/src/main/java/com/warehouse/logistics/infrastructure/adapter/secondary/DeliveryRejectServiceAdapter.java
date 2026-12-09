package com.warehouse.logistics.infrastructure.adapter.secondary;

import com.warehouse.deliveryreject.DeliveryRejectService;
import com.warehouse.logistics.application.port.primary.command.ShipmentRejectCommand;
import com.warehouse.logistics.application.port.primary.result.ShipmentRejectResult;
import com.warehouse.logistics.application.port.secondary.DeliveryRejectServicePort;
import com.warehouse.logistics.infrastructure.adapter.secondary.mapper.DeliveryRejectDtoMapper;

public class DeliveryRejectServiceAdapter implements DeliveryRejectServicePort {

    private final DeliveryRejectService deliveryRejectService;

    private final DeliveryRejectDtoMapper deliveryRejectDtoMapper;

    public DeliveryRejectServiceAdapter(final DeliveryRejectService deliveryRejectService,
                                      final DeliveryRejectDtoMapper deliveryRejectDtoMapper) {
        this.deliveryRejectService = deliveryRejectService;
        this.deliveryRejectDtoMapper = deliveryRejectDtoMapper;
    }

    @Override
    public ShipmentRejectResult reject(final ShipmentRejectCommand command) {
        return deliveryRejectDtoMapper.map(deliveryRejectService.processDeliveryReject(deliveryRejectDtoMapper.map(command)));
    }
}
