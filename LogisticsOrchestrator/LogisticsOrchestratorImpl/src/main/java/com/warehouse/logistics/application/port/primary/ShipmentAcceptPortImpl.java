package com.warehouse.logistics.application.port.primary;

import com.warehouse.logistics.application.port.primary.command.ShipmentAcceptCommand;
import com.warehouse.logistics.application.port.primary.result.ShipmentAcceptResult;
import com.warehouse.logistics.application.port.secondary.SupplierServicePort;
import com.warehouse.logistics.application.service.ShipmentAcceptDispatcher;
import com.warehouse.logistics.domain.enumeration.AcceptFailureReason;

public class ShipmentAcceptPortImpl implements ShipmentAcceptPort {

    private final ShipmentAcceptDispatcher shipmentAcceptDispatcher;

    private final SupplierServicePort supplierServicePort;

    public ShipmentAcceptPortImpl(final ShipmentAcceptDispatcher shipmentAcceptDispatcher,
                                  final SupplierServicePort supplierServicePort) {
        this.shipmentAcceptDispatcher = shipmentAcceptDispatcher;
        this.supplierServicePort = supplierServicePort;
    }

    @Override
    public ShipmentAcceptResult accept(final ShipmentAcceptCommand command) {
        if (command.supplierCode() == null) {
            return shipmentAcceptDispatcher.accept(command);
        }
        return supplierServicePort.findActiveSupplier(command.supplierCode())
                .map(courier -> shipmentAcceptDispatcher.acceptFromCourier(command, courier))
                .orElseGet(() -> shipmentAcceptDispatcher.reject(command, AcceptFailureReason.COURIER_NOT_FOUND));
    }
}
