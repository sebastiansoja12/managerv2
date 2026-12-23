package com.warehouse.deliveryreject.infrastructure.adapter.primary;

import static org.mapstruct.factory.Mappers.getMapper;

import com.warehouse.deliveryreject.DeliveryRejectService;
import com.warehouse.deliveryreject.application.port.primary.command.DeliveryRejectRequest;
import com.warehouse.deliveryreject.application.port.primary.DeliveryRejectPort;
import com.warehouse.deliveryreject.application.port.primary.result.DeliveryRejectResponse;
import com.warehouse.deliveryreject.dto.request.DeliveryRejectRequestDto;
import com.warehouse.deliveryreject.dto.response.DeliveryRejectResponseDto;
import com.warehouse.deliveryreject.infrastructure.adapter.primary.mapper.DeliveryRejectRequestMapper;
import com.warehouse.deliveryreject.infrastructure.adapter.primary.mapper.DeliveryRejectResponseMapper;

public class DeliveryRejectAdapter implements DeliveryRejectService {

    private final DeliveryRejectPort deliveryRejectPort;
    private final DeliveryRejectRequestMapper requestMapper = getMapper(DeliveryRejectRequestMapper.class);
    private final DeliveryRejectResponseMapper responseMapper = getMapper(DeliveryRejectResponseMapper.class);

    public DeliveryRejectAdapter(final DeliveryRejectPort deliveryRejectPort) {
        this.deliveryRejectPort = deliveryRejectPort;
    }

    @Override
    public DeliveryRejectResponseDto processDeliveryReject(final DeliveryRejectRequestDto deliveryRejectRequest) {
        final DeliveryRejectRequest request = requestMapper.map(deliveryRejectRequest);
        final DeliveryRejectResponse response = this.deliveryRejectPort.deliverReject(request);
        return responseMapper.map(response);
    }
}
