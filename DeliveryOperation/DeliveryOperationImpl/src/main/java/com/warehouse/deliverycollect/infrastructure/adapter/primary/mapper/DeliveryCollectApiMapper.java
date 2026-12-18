package com.warehouse.deliverycollect.infrastructure.adapter.primary.mapper;

import com.warehouse.deliverycollect.api.dto.CollectDetailDto;
import com.warehouse.deliverycollect.api.dto.CollectTypeDto;
import com.warehouse.deliverycollect.api.dto.DeliveryCollectRequestDto;
import com.warehouse.deliverycollect.api.dto.DeliveryCollectResponseDto;
import com.warehouse.deliverycollect.api.dto.DeliveryCollectResultDto;
import com.warehouse.deliverycollect.application.port.primary.command.DeliveryCollectRequest;
import com.warehouse.deliverycollect.application.port.primary.result.DeliveryCollectResponse;
import com.warehouse.deliverycollect.domain.enumeration.CollectType;
import com.warehouse.deliverycollect.domain.vo.CollectDetail;
import com.warehouse.deliverycollect.domain.vo.CollectResult;

public class DeliveryCollectApiMapper {

    public DeliveryCollectRequest map(final DeliveryCollectRequestDto deliveryCollectRequest) {
        return new DeliveryCollectRequest(deliveryCollectRequest.processId(),
                deliveryCollectRequest.collectDetails()
                        .stream()
                        .map(this::map)
                        .toList());
    }

    public DeliveryCollectResponseDto map(final DeliveryCollectResponse deliveryCollectResponse) {
        return new DeliveryCollectResponseDto(deliveryCollectResponse.results()
                .stream()
                .map(this::map)
                .toList());
    }

    private CollectDetail map(final CollectDetailDto collectDetail) {
        return new CollectDetail(collectDetail.trackingNumber(), map(collectDetail.collectType()));
    }

    private CollectType map(final CollectTypeDto collectType) {
        return switch (collectType) {
            case SCANNED -> CollectType.SCANNED;
            case MANUAL -> CollectType.MANUAL;
            case UNKNOWN -> CollectType.UNKNOWN;
        };
    }

    private DeliveryCollectResultDto map(final CollectResult collectResult) {
        return new DeliveryCollectResultDto(
                collectResult.trackingNumber(),
                collectResult.shipmentId(),
                collectResult.collected(),
                collectResult.errorCode(),
                collectResult.errorMessage());
    }
}
