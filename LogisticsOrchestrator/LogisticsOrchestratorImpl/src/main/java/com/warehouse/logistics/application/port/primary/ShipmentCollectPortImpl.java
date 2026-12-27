package com.warehouse.logistics.application.port.primary;

import com.warehouse.logistics.application.port.primary.command.DeliveryCollectRequest;
import com.warehouse.logistics.application.port.primary.result.DeliveryCollectResponse;
import com.warehouse.logistics.application.port.primary.result.ShipmentCollectDetail;
import com.warehouse.logistics.application.port.secondary.SupplierServicePort;
import com.warehouse.logistics.application.service.ShipmentCollectDispatcher;
import com.warehouse.logistics.application.service.ShipmentCollectValidation;
import com.warehouse.logistics.application.service.ShipmentCollectValidationService;
import com.warehouse.logistics.domain.enumeration.CollectFailureReason;
import com.warehouse.logistics.domain.exception.InvalidSupplierException;
import com.warehouse.logistics.domain.vo.SupplierAssignment;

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
        final SupplierAssignment collectingCourier = supplierServicePort.findCurrentSupplier()
                .orElseThrow(() -> new InvalidSupplierException(CollectFailureReason.COURIER_NOT_REGISTERED.message()));
        final ShipmentCollectValidation validation = shipmentCollectValidationService.validate(
                deliveryCollectRequest.trackingNumbers(), collectingCourier);
        validation.assignedToAnotherCourier().forEach(rejected ->
                shipmentCollectDispatcher.registerRejection(deliveryCollectRequest.processId(), rejected));
        if (validation.allRejected()) {
            return new DeliveryCollectResponse(validation.rejected());
        }
        final DeliveryCollectResponse response = shipmentCollectDispatcher.collect(
                new DeliveryCollectRequest(deliveryCollectRequest.processId(), validation.accepted()));
        response.details()
                .stream()
                .filter(ShipmentCollectDetail::collected)
                .forEach(detail -> shipmentCollectDispatcher.recordCollection(deliveryCollectRequest.processId(),
                        detail, collectingCourier));
        return new DeliveryCollectResponse(Stream.concat(response.details().stream(), validation.rejected().stream())
                .toList());
    }
}
