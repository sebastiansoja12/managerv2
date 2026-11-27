package com.warehouse.logistics.application.port.primary;

import java.util.Optional;

import com.warehouse.logistics.application.port.primary.command.ShipmentOutForDeliveryCommand;
import com.warehouse.logistics.application.port.primary.result.ShipmentOutForDeliveryDetail;
import com.warehouse.logistics.application.port.primary.result.ShipmentOutForDeliveryResult;
import com.warehouse.logistics.application.port.secondary.SupplierServicePort;
import com.warehouse.logistics.application.service.ShipmentOutForDeliveryDispatcher;
import com.warehouse.logistics.domain.vo.SupplierAssignment;

public class ShipmentOutForDeliveryPortImpl implements ShipmentOutForDeliveryPort {

    static final String COURIER_NOT_FOUND = "Current user is not registered as a courier";

    private final SupplierServicePort supplierServicePort;

    private final ShipmentOutForDeliveryDispatcher shipmentOutForDeliveryDispatcher;

    public ShipmentOutForDeliveryPortImpl(final SupplierServicePort supplierServicePort,
                                          final ShipmentOutForDeliveryDispatcher shipmentOutForDeliveryDispatcher) {
        this.supplierServicePort = supplierServicePort;
        this.shipmentOutForDeliveryDispatcher = shipmentOutForDeliveryDispatcher;
    }

    @Override
    public ShipmentOutForDeliveryResult sendOutForDelivery(final ShipmentOutForDeliveryCommand command) {
        final Optional<SupplierAssignment> courier = supplierServicePort.findCurrentSupplier();
        return new ShipmentOutForDeliveryResult(command.trackingNumbers()
                .stream()
                .map(trackingNumber -> courier
                        .map(assignment -> shipmentOutForDeliveryDispatcher.dispatch(command.processId(),
                                trackingNumber, assignment.supplierId()))
                        .orElseGet(() -> ShipmentOutForDeliveryDetail.failed(trackingNumber, COURIER_NOT_FOUND)))
                .toList());
    }
}
