package com.warehouse.logistics.infrastructure.adapter.secondary.mapper;

import com.warehouse.deliveryhandover.api.dto.DeliveryHandoverRequestDto;
import com.warehouse.deliveryhandover.api.dto.DeliveryHandoverResponseDto;
import com.warehouse.deliveryhandover.api.dto.DeliveryHandoverResultDto;
import com.warehouse.deliveryhandover.api.dto.DeliveryHandoverShipmentDto;
import com.warehouse.logistics.application.port.primary.command.ShipmentHandoverRequest;
import com.warehouse.logistics.application.port.primary.result.ShipmentHandoverDetail;
import com.warehouse.logistics.application.port.primary.result.ShipmentHandoverResponse;
import com.warehouse.logistics.domain.vo.HandoverShipment;

public class DeliveryHandoverDtoMapper {

    public DeliveryHandoverRequestDto map(final ShipmentHandoverRequest request) {
        return new DeliveryHandoverRequestDto(
                request.processId(),
                request.shipments().stream().map(this::map).toList(),
                request.recipientName(),
                request.signature(),
                request.registeredOffline());
    }

    public ShipmentHandoverResponse map(final DeliveryHandoverResponseDto response) {
        return new ShipmentHandoverResponse(
                response.results().stream().map(this::map).toList(),
                response.recipientSigned());
    }

    private DeliveryHandoverShipmentDto map(final HandoverShipment shipment) {
        return new DeliveryHandoverShipmentDto(
                shipment.trackingNumber(),
                shipment.code() == null ? null : shipment.code().value());
    }

    private ShipmentHandoverDetail map(final DeliveryHandoverResultDto result) {
        return new ShipmentHandoverDetail(
                result.trackingNumber(),
                result.shipmentId(),
                result.handedOver(),
                result.errorMessage());
    }
}
