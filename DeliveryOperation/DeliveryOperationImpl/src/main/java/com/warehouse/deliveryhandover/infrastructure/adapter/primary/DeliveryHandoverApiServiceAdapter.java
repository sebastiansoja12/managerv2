package com.warehouse.deliveryhandover.infrastructure.adapter.primary;

import com.warehouse.deliveryhandover.api.DeliveryHandoverApiService;
import com.warehouse.deliveryhandover.api.dto.DeliveryHandoverRequestDto;
import com.warehouse.deliveryhandover.api.dto.DeliveryHandoverResponseDto;
import com.warehouse.deliveryhandover.application.port.primary.DeliveryHandoverPort;
import com.warehouse.deliveryhandover.application.port.primary.command.DeliveryHandoverRequest;
import com.warehouse.deliveryhandover.application.port.primary.result.DeliveryHandoverResponse;
import com.warehouse.deliveryhandover.infrastructure.adapter.primary.mapper.DeliveryHandoverApiMapper;

public class DeliveryHandoverApiServiceAdapter implements DeliveryHandoverApiService {

    private final DeliveryHandoverPort deliveryHandoverPort;

    private final DeliveryHandoverApiMapper deliveryHandoverApiMapper;

    public DeliveryHandoverApiServiceAdapter(final DeliveryHandoverPort deliveryHandoverPort,
                                             final DeliveryHandoverApiMapper deliveryHandoverApiMapper) {
        this.deliveryHandoverPort = deliveryHandoverPort;
        this.deliveryHandoverApiMapper = deliveryHandoverApiMapper;
    }

    @Override
    public DeliveryHandoverResponseDto handOver(final DeliveryHandoverRequestDto deliveryHandoverRequest) {
        final DeliveryHandoverRequest request = deliveryHandoverApiMapper.map(deliveryHandoverRequest);
        final DeliveryHandoverResponse response = deliveryHandoverPort.handOver(request);
        return deliveryHandoverApiMapper.map(response);
    }
}
