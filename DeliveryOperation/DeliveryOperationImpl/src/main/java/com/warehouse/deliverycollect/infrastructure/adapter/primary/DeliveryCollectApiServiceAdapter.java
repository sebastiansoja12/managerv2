package com.warehouse.deliverycollect.infrastructure.adapter.primary;

import com.warehouse.deliverycollect.api.DeliveryCollectApiService;
import com.warehouse.deliverycollect.api.dto.DeliveryCollectRequestDto;
import com.warehouse.deliverycollect.api.dto.DeliveryCollectResponseDto;
import com.warehouse.deliverycollect.application.port.primary.DeliveryCollectPort;
import com.warehouse.deliverycollect.application.port.primary.command.DeliveryCollectRequest;
import com.warehouse.deliverycollect.application.port.primary.result.DeliveryCollectResponse;
import com.warehouse.deliverycollect.infrastructure.adapter.primary.mapper.DeliveryCollectApiMapper;

public class DeliveryCollectApiServiceAdapter implements DeliveryCollectApiService {

    private final DeliveryCollectPort deliveryCollectPort;

    private final DeliveryCollectApiMapper deliveryCollectApiMapper;

    public DeliveryCollectApiServiceAdapter(final DeliveryCollectPort deliveryCollectPort,
                                            final DeliveryCollectApiMapper deliveryCollectApiMapper) {
        this.deliveryCollectPort = deliveryCollectPort;
        this.deliveryCollectApiMapper = deliveryCollectApiMapper;
    }

    @Override
    public DeliveryCollectResponseDto collect(final DeliveryCollectRequestDto deliveryCollectRequest) {
        final DeliveryCollectRequest request = deliveryCollectApiMapper.map(deliveryCollectRequest);
        final DeliveryCollectResponse response = deliveryCollectPort.collect(request);
        return deliveryCollectApiMapper.map(response);
    }
}
