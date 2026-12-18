package com.warehouse.logistics.application.port.primary;

import com.warehouse.logistics.application.port.primary.command.DeliveryCollectRequest;
import com.warehouse.logistics.application.port.primary.result.DeliveryCollectResponse;
import com.warehouse.logistics.application.port.primary.result.ShipmentCollectDetail;
import com.warehouse.logistics.application.port.secondary.SupplierServicePort;
import com.warehouse.logistics.application.service.ShipmentCollectDispatcher;
import com.warehouse.logistics.application.service.ShipmentCollectValidation;
import com.warehouse.logistics.application.service.ShipmentCollectValidationService;

import java.util.stream.Stream;

public class ShipmentCollectPortImpl implements ShipmentCollectPort {

    private final ShipmentCollectDispatcher shipmentCollectDispatcher;

    private final SupplierServicePort supplierServicePort;

    private final ShipmentCollectValidationService shipmentCollectValidationService;

    public ShipmentCollectPortImpl(final ShipmentCollectDispatcher shipmentCollectDispatcher,
                                   final SupplierServicePort supplierServicePort,
                                   final ShipmentCollectValidationService shipmentCollectValidationService) {
        this.shipmentCollectDispatcher = shipmentCollectDispatcher;
        this.supplierServicePort = supplierServicePort;
        this.shipmentCollectValidationService = shipmentCollectValidationService;
    }

    @Override
    public DeliveryCollectResponse collect(final DeliveryCollectRequest deliveryCollectRequest) {
        final ShipmentCollectValidation validation =
                shipmentCollectValidationService.validate(deliveryCollectRequest.trackingNumbers());
        if (validation.allRejected()) {
            return new DeliveryCollectResponse(validation.rejected());
        }
        final DeliveryCollectResponse response = shipmentCollectDispatcher.collect(
                new DeliveryCollectRequest(deliveryCollectRequest.processId(), validation.accepted()));
        supplierServicePort.findCurrentSupplier().ifPresent(supplier -> response.details()
                .stream()
                .filter(ShipmentCollectDetail::collected)
                .forEach(detail -> shipmentCollectDispatcher.assignSupplier(deliveryCollectRequest.processId(), detail, supplier)));
        return new DeliveryCollectResponse(Stream.concat(response.details().stream(), validation.rejected().stream())
                .toList());
    }
}
