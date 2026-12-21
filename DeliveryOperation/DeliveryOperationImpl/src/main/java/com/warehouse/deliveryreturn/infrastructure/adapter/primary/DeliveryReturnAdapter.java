package com.warehouse.deliveryreturn.infrastructure.adapter.primary;

import com.warehouse.deliveryreturn.application.port.primary.DeliveryReturnPort;
import com.warehouse.deliveryreturn.domain.vo.DeliveryReturnRequest;
import com.warehouse.deliveryreturn.domain.vo.DeliveryReturnResponse;
import com.warehouse.deliveryreturn.infrastructure.adapter.primary.mapper.DeliveryReturnApiMapper;
import com.warehouse.deliveryreturn.infrastructure.api.DeliveryReturnService;
import com.warehouse.deliveryreturn.infrastructure.api.dto.DeliveryReturnRequestDto;
import com.warehouse.deliveryreturn.infrastructure.api.dto.DeliveryReturnResponseDto;

public class DeliveryReturnAdapter implements DeliveryReturnService {

    private final DeliveryReturnPort deliveryReturnPort;

    private final DeliveryReturnApiMapper deliveryReturnApiMapper;

    public DeliveryReturnAdapter(final DeliveryReturnPort deliveryReturnPort,
                                 final DeliveryReturnApiMapper deliveryReturnApiMapper) {
        this.deliveryReturnPort = deliveryReturnPort;
        this.deliveryReturnApiMapper = deliveryReturnApiMapper;
    }

    @Override
    public DeliveryReturnResponseDto processDeliveryReturn(final DeliveryReturnRequestDto deliveryReturnRequest) {
        final DeliveryReturnRequest request = deliveryReturnApiMapper.map(deliveryReturnRequest);
        final DeliveryReturnResponse response = deliveryReturnPort.deliverReturn(request);
        return deliveryReturnApiMapper.map(response);
    }
}
