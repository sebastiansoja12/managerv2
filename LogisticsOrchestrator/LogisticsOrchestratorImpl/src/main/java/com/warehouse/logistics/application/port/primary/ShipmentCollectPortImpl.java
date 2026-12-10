package com.warehouse.logistics.application.port.primary;

import com.warehouse.logistics.application.port.primary.command.ShipmentCollectCommand;
import com.warehouse.logistics.application.port.primary.result.ShipmentCollectDetail;
import com.warehouse.logistics.application.port.primary.result.ShipmentCollectResult;
import com.warehouse.logistics.application.port.secondary.SupplierServicePort;
import com.warehouse.logistics.application.service.ShipmentCollectDispatcher;

public class ShipmentCollectPortImpl implements ShipmentCollectPort {

    private final ShipmentCollectDispatcher shipmentCollectDispatcher;

    private final SupplierServicePort supplierServicePort;

    public ShipmentCollectPortImpl(final ShipmentCollectDispatcher shipmentCollectDispatcher,
                                   final SupplierServicePort supplierServicePort) {
        this.shipmentCollectDispatcher = shipmentCollectDispatcher;
        this.supplierServicePort = supplierServicePort;
    }

    @Override
    public ShipmentCollectResult collect(final ShipmentCollectCommand command) {
        final ShipmentCollectResult result = shipmentCollectDispatcher.collect(command);
        supplierServicePort.findCurrentSupplier().ifPresent(supplier -> result.details()
                .stream()
                .filter(ShipmentCollectDetail::collected)
                .forEach(detail -> shipmentCollectDispatcher.assignSupplier(command.processId(), detail, supplier)));
        return result;
    }
}
