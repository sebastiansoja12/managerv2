package com.warehouse.deliveryhandover.infrastructure.adapter.primary.mapper;

import com.warehouse.deliveryhandover.api.dto.DeliveryHandoverRequestDto;
import com.warehouse.deliveryhandover.api.dto.DeliveryHandoverResponseDto;
import com.warehouse.deliveryhandover.api.dto.DeliveryHandoverResultDto;
import com.warehouse.deliveryhandover.api.dto.DeliveryHandoverShipmentDto;
import com.warehouse.deliveryhandover.api.dto.HandoverTypeDto;
import com.warehouse.deliveryhandover.application.port.primary.command.DeliveryHandoverRequest;
import com.warehouse.deliveryhandover.application.port.primary.result.DeliveryHandoverResponse;
import com.warehouse.deliveryhandover.domain.enumeration.HandoverType;
import com.warehouse.deliveryhandover.domain.vo.HandoverCode;
import com.warehouse.deliveryhandover.domain.vo.HandoverResponse;
import com.warehouse.deliveryhandover.domain.vo.HandoverShipment;

import java.util.Optional;

public class DeliveryHandoverApiMapper {

    public DeliveryHandoverRequest map(final DeliveryHandoverRequestDto deliveryHandoverRequest) {
        return new DeliveryHandoverRequest(
                deliveryHandoverRequest.processId(),
                Optional.ofNullable(deliveryHandoverRequest.shipments())
                        .map(shipments -> shipments.stream()
                                .map(this::map)
                                .toList())
                        .orElse(null),
                deliveryHandoverRequest.recipientName(),
                deliveryHandoverRequest.signature(),
                deliveryHandoverRequest.registeredOffline(),
                deliveryHandoverRequest.handoverPlace(),
                deliveryHandoverRequest.handoverNote());
    }

    public DeliveryHandoverResponseDto map(final DeliveryHandoverResponse deliveryHandoverResponse) {
        return new DeliveryHandoverResponseDto(deliveryHandoverResponse.results()
                .stream()
                .map(this::map)
                .toList(), deliveryHandoverResponse.recipientSigned());
    }

    private HandoverShipment map(final DeliveryHandoverShipmentDto shipment) {
        return new HandoverShipment(shipment.trackingNumber(),
                Optional.ofNullable(shipment.handoverCode()).map(HandoverCode::new).orElse(null),
                map(shipment.handoverType()));
    }

    private HandoverType map(final HandoverTypeDto handoverType) {
        return switch (handoverType) {
            case SCANNED -> HandoverType.SCANNED;
            case MANUAL -> HandoverType.MANUAL;
            case UNKNOWN -> HandoverType.UNKNOWN;
        };
    }

    private DeliveryHandoverResultDto map(final HandoverResponse handoverResponse) {
        return new DeliveryHandoverResultDto(
                handoverResponse.trackingNumber(),
                handoverResponse.shipmentId(),
                handoverResponse.handedOver(),
                handoverResponse.errorCode(),
                handoverResponse.errorMessage());
    }
}
