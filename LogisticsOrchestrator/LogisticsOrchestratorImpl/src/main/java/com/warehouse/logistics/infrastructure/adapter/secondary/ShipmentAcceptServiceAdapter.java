package com.warehouse.logistics.infrastructure.adapter.secondary;

import com.warehouse.commonassets.identificator.ShipmentId;
import com.warehouse.logistics.application.port.secondary.AcceptShipmentInDepartmentRequest;
import com.warehouse.logistics.application.port.secondary.ShipmentAcceptServicePort;
import com.warehouse.shipment.infrastructure.ShipmentLogisticsApiService;

public class ShipmentAcceptServiceAdapter implements ShipmentAcceptServicePort {

    private final ShipmentLogisticsApiService shipmentLogisticsApiService;

    public ShipmentAcceptServiceAdapter(final ShipmentLogisticsApiService shipmentLogisticsApiService) {
        this.shipmentLogisticsApiService = shipmentLogisticsApiService;
    }

    @Override
    public ShipmentId acceptInDepartment(final AcceptShipmentInDepartmentRequest request) {
        return shipmentLogisticsApiService.acceptShipmentInDepartment(request.trackingNumber(),
                request.supplierId(), request.vehicleId()).shipmentId();
    }
}
