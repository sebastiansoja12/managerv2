package com.warehouse.logistics.infrastructure.adapter.secondary.mapper;

import com.warehouse.deliverycollect.api.dto.CollectDetailDto;
import com.warehouse.deliverycollect.api.dto.CollectTypeDto;
import com.warehouse.deliverycollect.api.dto.DeliveryCollectRequestDto;
import com.warehouse.deliverycollect.api.dto.DeliveryCollectResponseDto;
import com.warehouse.deliverycollect.api.dto.DeliveryCollectResultDto;
import com.warehouse.logistics.application.port.primary.command.DeliveryCollectRequest;
import com.warehouse.logistics.application.port.primary.result.DeliveryCollectResponse;
import com.warehouse.logistics.application.port.primary.result.ShipmentCollectDetail;
import com.warehouse.logistics.domain.enumeration.CollectType;
import com.warehouse.logistics.domain.vo.CollectDetail;

public class DeliveryCollectDtoMapper {

    public DeliveryCollectRequestDto map(final DeliveryCollectRequest deliveryCollectRequest) {
        return new DeliveryCollectRequestDto(deliveryCollectRequest.processId(),
                deliveryCollectRequest.trackingNumbers()
                        .stream()
                        .map(this::map)
                        .toList());
    }

    public DeliveryCollectResponse map(final DeliveryCollectResponseDto deliveryCollectResponse) {
        return new DeliveryCollectResponse(deliveryCollectResponse.results()
                .stream()
                .map(this::map)
                .toList());
    }

    private CollectDetailDto map(final CollectDetail collectDetail) {
        return new CollectDetailDto(collectDetail.trackingNumber(), map(collectDetail.collectType()));
    }

    private CollectTypeDto map(final CollectType collectType) {
        return switch (collectType) {
            case SCANNED -> CollectTypeDto.SCANNED;
            case MANUAL -> CollectTypeDto.MANUAL;
            case UNKNOWN -> CollectTypeDto.UNKNOWN;
        };
    }

    private ShipmentCollectDetail map(final DeliveryCollectResultDto result) {
        return new ShipmentCollectDetail(result.trackingNumber(), result.shipmentId(), result.collected(),
                result.errorCode(), result.errorMessage());
    }
}
