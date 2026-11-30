package com.warehouse.logistics.infrastructure.adapter.secondary;

import com.warehouse.commonassets.identificator.ShipmentId;
import com.warehouse.commonassets.identificator.TrackingNumber;
import com.warehouse.logistics.application.port.secondary.ShipmentOutForDeliveryServicePort;
import com.warehouse.shipment.infrastructure.ShipmentApiService;

public class ShipmentOutForDeliveryServiceAdapter implements ShipmentOutForDeliveryServicePort {

    private final ShipmentApiService shipmentApiService;

    public ShipmentOutForDeliveryServiceAdapter(final ShipmentApiService shipmentApiService) {
        this.shipmentApiService = shipmentApiService;
    }

    @Override
    public ShipmentId findShipmentId(final TrackingNumber trackingNumber) {
        return shipmentApiService.getShipment(trackingNumber).shipmentId();
    }

    @Override
    public ShipmentId sendOutForDelivery(final TrackingNumber trackingNumber) {
        return shipmentApiService.sendShipmentOutForDelivery(trackingNumber).shipmentId();
    }
}
