package com.warehouse.logistics.infrastructure.adapter.secondary;

import com.warehouse.deliverycollect.api.DeliveryCollectApiService;
import com.warehouse.deliverycollect.api.dto.DeliveryCollectRequestDto;
import com.warehouse.deliverycollect.api.dto.DeliveryCollectResponseDto;
import com.warehouse.logistics.application.port.primary.command.DeliveryCollectRequest;
import com.warehouse.logistics.application.port.primary.result.DeliveryCollectResponse;
import com.warehouse.logistics.application.port.secondary.DeliveryCollectServicePort;
import com.warehouse.logistics.infrastructure.adapter.secondary.mapper.DeliveryCollectDtoMapper;

public class DeliveryCollectServiceAdapter implements DeliveryCollectServicePort {

    private final DeliveryCollectApiService deliveryCollectApiService;

    private final DeliveryCollectDtoMapper deliveryCollectDtoMapper;

    public DeliveryCollectServiceAdapter(final DeliveryCollectApiService deliveryCollectApiService,
                                         final DeliveryCollectDtoMapper deliveryCollectDtoMapper) {
        this.deliveryCollectApiService = deliveryCollectApiService;
        this.deliveryCollectDtoMapper = deliveryCollectDtoMapper;
    }

    @Override
    public DeliveryCollectResponse collect(final DeliveryCollectRequest deliveryCollectRequest) {
        final DeliveryCollectRequestDto request = deliveryCollectDtoMapper.map(deliveryCollectRequest);
        final DeliveryCollectResponseDto response = deliveryCollectApiService.collect(request);
        return deliveryCollectDtoMapper.map(response);
    }
}
