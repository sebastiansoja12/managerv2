package com.warehouse.logistics.infrastructure.adapter.secondary;

import com.warehouse.deliveryhandover.api.DeliveryHandoverApiService;
import com.warehouse.deliveryhandover.api.dto.DeliveryHandoverRequestDto;
import com.warehouse.deliveryhandover.api.dto.DeliveryHandoverResponseDto;
import com.warehouse.logistics.application.port.primary.command.ShipmentHandoverRequest;
import com.warehouse.logistics.application.port.primary.result.ShipmentHandoverResponse;
import com.warehouse.logistics.application.port.secondary.DeliveryHandoverServicePort;
import com.warehouse.logistics.infrastructure.adapter.secondary.mapper.DeliveryHandoverDtoMapper;

public class DeliveryHandoverServiceAdapter implements DeliveryHandoverServicePort {

    private final DeliveryHandoverApiService deliveryHandoverApiService;

    private final DeliveryHandoverDtoMapper deliveryHandoverDtoMapper;

    public DeliveryHandoverServiceAdapter(final DeliveryHandoverApiService deliveryHandoverApiService,
                                          final DeliveryHandoverDtoMapper deliveryHandoverDtoMapper) {
        this.deliveryHandoverApiService = deliveryHandoverApiService;
        this.deliveryHandoverDtoMapper = deliveryHandoverDtoMapper;
    }

    @Override
    public ShipmentHandoverResponse handOver(final ShipmentHandoverRequest request) {
        final DeliveryHandoverRequestDto deliveryHandoverRequest = deliveryHandoverDtoMapper.map(request);
        final DeliveryHandoverResponseDto response = deliveryHandoverApiService.handOver(deliveryHandoverRequest);
        return deliveryHandoverDtoMapper.map(response);
    }
}
