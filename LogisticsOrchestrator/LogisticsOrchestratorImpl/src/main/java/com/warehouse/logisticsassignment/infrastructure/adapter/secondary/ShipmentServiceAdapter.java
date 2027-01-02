package com.warehouse.logisticsassignment.infrastructure.adapter.secondary;

import java.util.Collection;
import java.util.Map;

import com.warehouse.commonassets.identificator.ShipmentId;
import com.warehouse.commonassets.identificator.TrackingNumber;
import com.warehouse.logisticsassignment.application.port.secondary.ShipmentServicePort;
import com.warehouse.shipment.infrastructure.ShipmentLogisticsApiService;

public class ShipmentServiceAdapter implements ShipmentServicePort {

    private final ShipmentLogisticsApiService shipmentLogisticsApiService;

    public ShipmentServiceAdapter(final ShipmentLogisticsApiService shipmentLogisticsApiService) {
        this.shipmentLogisticsApiService = shipmentLogisticsApiService;
    }

    @Override
    public Map<ShipmentId, String> findRecipientPostalCodes(final Collection<ShipmentId> shipmentIds) {
        return shipmentIds.isEmpty() ? Map.of() : this.shipmentLogisticsApiService.findRecipientPostalCodes(shipmentIds);
    }

    @Override
    public Map<ShipmentId, TrackingNumber> findTrackingNumbers(final Collection<ShipmentId> shipmentIds) {
        return shipmentIds.isEmpty() ? Map.of() : this.shipmentLogisticsApiService.findTrackingNumbers(shipmentIds);
    }
}
