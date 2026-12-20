package com.warehouse.logistics.infrastructure.adapter.secondary.mapper;

import com.warehouse.deliveryhandover.api.dto.DeliveryHandoverRequestDto;
import com.warehouse.deliveryhandover.api.dto.DeliveryHandoverResponseDto;
import com.warehouse.deliveryhandover.api.dto.DeliveryHandoverResultDto;
import com.warehouse.deliveryhandover.api.dto.DeliveryHandoverShipmentDto;
import com.warehouse.deliveryhandover.api.dto.HandoverTypeDto;
import com.warehouse.logistics.application.port.primary.command.ShipmentHandoverRequest;
import com.warehouse.logistics.application.port.primary.result.ShipmentHandoverDetail;
import com.warehouse.logistics.application.port.primary.result.ShipmentHandoverResponse;
import com.warehouse.logistics.domain.enumeration.HandoverType;
import com.warehouse.logistics.domain.vo.HandoverShipment;

public class DeliveryHandoverDtoMapper {

    public DeliveryHandoverRequestDto map(final ShipmentHandoverRequest request) {
        return new DeliveryHandoverRequestDto(
                request.processId(),
                request.shipments().stream().map(this::map).toList(),
                request.recipientName(),
                request.signature(),
                request.registeredOffline(),
                request.handoverPlace(),
                request.handoverNote());
    }

    public ShipmentHandoverResponse map(final DeliveryHandoverResponseDto response) {
        return new ShipmentHandoverResponse(
                response.results().stream().map(this::map).toList(),
                response.recipientSigned());
    }

    private DeliveryHandoverShipmentDto map(final HandoverShipment shipment) {
        return new DeliveryHandoverShipmentDto(
                shipment.trackingNumber(),
                shipment.code() == null ? null : shipment.code().value(),
                map(shipment.handoverType()));
    }

    private HandoverTypeDto map(final HandoverType handoverType) {
        return switch (handoverType) {
            case SCANNED -> HandoverTypeDto.SCANNED;
            case MANUAL -> HandoverTypeDto.MANUAL;
            case UNKNOWN -> HandoverTypeDto.UNKNOWN;
        };
    }

    private ShipmentHandoverDetail map(final DeliveryHandoverResultDto result) {
        return new ShipmentHandoverDetail(
                result.trackingNumber(),
                result.shipmentId(),
                result.handedOver(),
                result.errorCode(),
                result.errorMessage());
    }
}
