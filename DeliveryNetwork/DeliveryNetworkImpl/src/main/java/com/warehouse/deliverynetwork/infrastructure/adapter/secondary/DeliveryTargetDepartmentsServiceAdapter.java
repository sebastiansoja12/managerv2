package com.warehouse.deliverynetwork.infrastructure.adapter.secondary;

import com.warehouse.commonassets.enumeration.delivery.DeliveryTargetType;
import com.warehouse.commonassets.identificator.ShipmentId;
import com.warehouse.commonassets.identificator.TrackingNumber;
import com.warehouse.delivery.api.DeliveryApiService;
import com.warehouse.delivery.api.dto.DeliveryRouteDto;
import com.warehouse.delivery.api.dto.DeliveryTargetDto;
import com.warehouse.deliverynetwork.application.port.secondary.ShipmentDeliveryServicePort;
import com.warehouse.deliverynetwork.domain.vo.ShipmentDepartments;
import com.warehouse.shipment.infrastructure.ShipmentApiService;

public class DeliveryTargetDepartmentsServiceAdapter implements ShipmentDeliveryServicePort {

    private final ShipmentApiService shipmentApiService;
    private final DeliveryApiService deliveryApiService;

    public DeliveryTargetDepartmentsServiceAdapter(final ShipmentApiService shipmentApiService,
                                                   final DeliveryApiService deliveryApiService) {
        this.shipmentApiService = shipmentApiService;
        this.deliveryApiService = deliveryApiService;
    }

    @Override
    public ShipmentDepartments getShipmentDepartments(final TrackingNumber trackingNumber) {
        final ShipmentId shipmentId = this.shipmentApiService.getShipmentTracking(trackingNumber).shipmentId();
        final DeliveryRouteDto route = this.deliveryApiService.getLatestDelivery(
                new DeliveryTargetDto(DeliveryTargetType.SHIPMENT, shipmentId.getValue().toString())).route();
        return new ShipmentDepartments(shipmentId, trackingNumber, route.originDepartmentId(),
                route.destinationDepartmentId());
    }
}
