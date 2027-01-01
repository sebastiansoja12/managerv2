package com.warehouse.logistics.infrastructure.adapter.secondary;

import com.warehouse.deliveryreject.DeliveryRejectService;
import com.warehouse.deliveryreject.dto.request.DeliveryRejectRequestDto;
import com.warehouse.deliveryreject.dto.response.DeliveryRejectResponseDto;
import com.warehouse.logistics.application.port.primary.command.DeliveryRejectRequest;
import com.warehouse.logistics.application.port.primary.result.DeliveryRejectResponse;
import com.warehouse.logistics.application.port.secondary.DeliveryRejectServicePort;
import com.warehouse.logistics.infrastructure.adapter.secondary.mapper.DeliveryRejectRequestMapper;
import com.warehouse.logistics.infrastructure.adapter.secondary.mapper.DeliveryRejectResponseMapper;

public class DeliveryRejectServiceAdapter implements DeliveryRejectServicePort {

    private final DeliveryRejectService deliveryRejectService;

    private final DeliveryRejectRequestMapper requestMapper;

    private final DeliveryRejectResponseMapper responseMapper;

    public DeliveryRejectServiceAdapter(final DeliveryRejectService deliveryRejectService,
                                        final DeliveryRejectRequestMapper requestMapper,
                                        final DeliveryRejectResponseMapper responseMapper) {
        this.deliveryRejectService = deliveryRejectService;
        this.requestMapper = requestMapper;
        this.responseMapper = responseMapper;
    }

    @Override
    public DeliveryRejectResponse reject(final DeliveryRejectRequest deliveryRejectRequest) {
        final DeliveryRejectRequestDto request = requestMapper.map(deliveryRejectRequest);
        final DeliveryRejectResponseDto response = deliveryRejectService.processDeliveryReject(request);
        return responseMapper.map(response);
    }
}
