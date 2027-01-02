package com.warehouse.shipment.infrastructure.adapter.secondary;

import com.warehouse.commonassets.enumeration.delivery.DeliveryTargetType;
import com.warehouse.commonassets.identificator.DepartmentId;
import com.warehouse.commonassets.identificator.ShipmentId;
import com.warehouse.delivery.api.DeliveryApiService;
import com.warehouse.delivery.api.dto.DeliveryDto;
import com.warehouse.delivery.api.dto.DeliveryRouteDto;
import com.warehouse.delivery.api.dto.DeliveryTargetDto;
import com.warehouse.shipment.application.port.secondary.DeliveryDepartmentServicePort;

import java.util.Optional;

public class DeliveryDepartmentServiceAdapter implements DeliveryDepartmentServicePort {

    private final DeliveryApiService deliveryApiService;

    public DeliveryDepartmentServiceAdapter(final DeliveryApiService deliveryApiService) {
        this.deliveryApiService = deliveryApiService;
    }

    @Override
    public Optional<DepartmentId> findOriginDepartmentId(final ShipmentId shipmentId) {
        return findLatestRoute(shipmentId).map(DeliveryRouteDto::originDepartmentId);
    }

    @Override
    public Optional<DepartmentId> findDestinationDepartmentId(final ShipmentId shipmentId) {
        return findLatestRoute(shipmentId).map(DeliveryRouteDto::destinationDepartmentId);
    }

    private Optional<DeliveryRouteDto> findLatestRoute(final ShipmentId shipmentId) {
        return this.deliveryApiService.findLatestDelivery(
                new DeliveryTargetDto(DeliveryTargetType.SHIPMENT, shipmentId.getValue().toString()))
                .map(DeliveryDto::route);
    }
}
