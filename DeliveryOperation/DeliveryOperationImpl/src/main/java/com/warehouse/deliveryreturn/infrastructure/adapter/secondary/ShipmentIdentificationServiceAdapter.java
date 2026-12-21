package com.warehouse.deliveryreturn.infrastructure.adapter.secondary;

import com.warehouse.commonassets.identificator.ShipmentId;
import com.warehouse.commonassets.identificator.TrackingNumber;
import com.warehouse.deliveryreturn.application.port.secondary.ShipmentIdentificationServicePort;
import com.warehouse.deliveryreturn.domain.vo.IdentifiedShipment;
import com.warehouse.shipment.infrastructure.ShipmentApiService;
import com.warehouse.shipment.infrastructure.dto.ShipmentDetailsDto;

import java.util.List;
import java.util.Optional;

public class ShipmentIdentificationServiceAdapter implements ShipmentIdentificationServicePort {

    private final ShipmentApiService shipmentApiService;

    public ShipmentIdentificationServiceAdapter(final ShipmentApiService shipmentApiService) {
        this.shipmentApiService = shipmentApiService;
    }

    @Override
    public Optional<IdentifiedShipment> identify(final TrackingNumber trackingNumber) {
        return Optional.ofNullable(trackingNumber)
                .map(TrackingNumber::value)
                .map(String::trim)
                .map(TrackingNumber::new)
                .flatMap(this::findShipmentId)
                .map(this::loadShipment);
    }

    private Optional<ShipmentId> findShipmentId(final TrackingNumber trackingNumber) {
        return shipmentApiService.findShipmentIds(List.of(trackingNumber)).values().stream().findFirst();
    }

    private IdentifiedShipment loadShipment(final ShipmentId shipmentId) {
        final ShipmentDetailsDto shipment = shipmentApiService.getShipment(shipmentId);
        final ShipmentId sourceShipmentId = shipmentApiService.findSourceShipment(shipmentId)
                .map(ShipmentDetailsDto::shipmentId)
                .orElse(null);
        return new IdentifiedShipment(shipment.shipmentId(), shipment.status(), sourceShipmentId);
    }
}
