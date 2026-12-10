package com.warehouse.logistics.infrastructure.adapter.secondary;

import com.warehouse.commonassets.identificator.ShipmentId;
import com.warehouse.commonassets.identificator.TrackingNumber;
import com.warehouse.logistics.application.port.secondary.ShipmentOutForDeliveryServicePort;
import com.warehouse.shipment.infrastructure.ShipmentLogisticsApiService;

public class ShipmentOutForDeliveryServiceAdapter implements ShipmentOutForDeliveryServicePort {

    private final ShipmentLogisticsApiService shipmentLogisticsApiService;

    public ShipmentOutForDeliveryServiceAdapter(final ShipmentLogisticsApiService shipmentLogisticsApiService) {
        this.shipmentLogisticsApiService = shipmentLogisticsApiService;
    }

    @Override
    public ShipmentId findShipmentId(final TrackingNumber trackingNumber) {
        return shipmentLogisticsApiService.getShipment(trackingNumber).shipmentId();
    }

    @Override
    public ShipmentId sendOutForDelivery(final TrackingNumber trackingNumber) {
        return shipmentLogisticsApiService.sendShipmentOutForDelivery(trackingNumber).shipmentId();
    }
}
