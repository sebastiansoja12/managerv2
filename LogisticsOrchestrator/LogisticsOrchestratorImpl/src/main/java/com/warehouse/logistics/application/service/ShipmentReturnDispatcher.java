package com.warehouse.logistics.application.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.warehouse.commonassets.exception.ProcessException;
import com.warehouse.logistics.application.port.primary.command.ShipmentReturnCommand;
import com.warehouse.logistics.application.port.primary.result.ShipmentReturnDetail;
import com.warehouse.logistics.application.port.primary.result.ShipmentReturnResult;
import com.warehouse.logistics.application.port.secondary.DeliveryReturnServicePort;

public class ShipmentReturnDispatcher {

    private static final Logger log = LoggerFactory.getLogger(ShipmentReturnDispatcher.class);

    private final DeliveryReturnServicePort deliveryReturnServicePort;

    public ShipmentReturnDispatcher(final DeliveryReturnServicePort deliveryReturnServicePort) {
        this.deliveryReturnServicePort = deliveryReturnServicePort;
    }

    public ShipmentReturnResult dispatch(final ShipmentReturnCommand command) {
        try {
            return deliveryReturnServicePort.returnShipments(command);
        } catch (final ProcessException exception) {
            throw exception;
        } catch (final RuntimeException exception) {
            log.warn("Shipments could not be returned in process {}: {}", command.processId().value(),
                    exception.getMessage());
            return new ShipmentReturnResult(command.items()
                    .stream()
                    .map(item -> ShipmentReturnDetail.failed(item, exception.getMessage()))
                    .toList());
        }
    }
}
