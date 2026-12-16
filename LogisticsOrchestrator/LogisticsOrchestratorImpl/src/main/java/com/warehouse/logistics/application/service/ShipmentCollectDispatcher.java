package com.warehouse.logistics.application.service;

import java.time.Instant;

import com.warehouse.commonassets.enumeration.ProcessType;
import com.warehouse.commonassets.enumeration.ServiceType;
import com.warehouse.commonassets.identificator.ProcessId;
import com.warehouse.commonassets.identificator.TrackingNumber;
import com.warehouse.logistics.application.port.primary.command.ShipmentCollectCommand;
import com.warehouse.logistics.application.port.primary.result.ShipmentCollectDetail;
import com.warehouse.logistics.application.port.primary.result.ShipmentCollectResult;
import com.warehouse.logistics.application.port.secondary.DeliveryCollectServicePort;
import com.warehouse.logistics.application.port.secondary.DeliveryServicePort;
import com.warehouse.logistics.application.port.secondary.ProcessHubServicePort;
import com.warehouse.logistics.domain.vo.ProcessCommunication;
import com.warehouse.logistics.domain.vo.SupplierAssignment;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class ShipmentCollectDispatcher {

    private static final Logger log = LoggerFactory.getLogger(ShipmentCollectDispatcher.class);

    private final DeliveryCollectServicePort deliveryCollectServicePort;

    private final DeliveryServicePort deliveryServicePort;

    private final ProcessHubServicePort processHubServicePort;

    public ShipmentCollectDispatcher(final DeliveryCollectServicePort deliveryCollectServicePort,
                                     final DeliveryServicePort deliveryServicePort,
                                     final ProcessHubServicePort processHubServicePort) {
        this.deliveryCollectServicePort = deliveryCollectServicePort;
        this.deliveryServicePort = deliveryServicePort;
        this.processHubServicePort = processHubServicePort;
    }

    public ShipmentCollectResult collect(final ShipmentCollectCommand command) {
        final Instant startedAt = Instant.now();
        final String request = "DeliveryCollectRequest{trackingNumbers=%s}".formatted(command.trackingNumbers()
                .stream()
                .map(TrackingNumber::value)
                .toList());
        try {
            final ShipmentCollectResult result = deliveryCollectServicePort.collect(command);
            final long collected = result.details().stream().filter(ShipmentCollectDetail::collected).count();
            processHubServicePort.registerDeliveryCollect(ProcessCommunication.succeeded(command.processId(),
                    ProcessType.COLLECT, ServiceType.DELIVERY_OPERATION, startedAt, request,
                    "DeliveryCollectResponse{collected=%d, failed=%d}"
                            .formatted(collected, result.details().size() - collected)));
            return result;
        } catch (final RuntimeException exception) {
            processHubServicePort.registerDeliveryCollect(ProcessCommunication.failed(command.processId(),
                    ProcessType.COLLECT, ServiceType.DELIVERY_OPERATION, startedAt, request, exception));
            throw exception;
        }
    }

    public void assignSupplier(final ProcessId processId,
                               final ShipmentCollectDetail detail,
                               final SupplierAssignment supplier) {
        final Instant startedAt = Instant.now();
        final String request = "AssignShipmentSupplierRequest{shipmentId=%s, supplierId=%s, vehicleId=%s}"
                .formatted(detail.shipmentId().getValue(), supplier.supplierId().value(),
                        supplier.vehicleId() == null ? null : supplier.vehicleId().value());
        try {
            deliveryServicePort.assignShipmentSupplier(detail.shipmentId(), supplier.supplierId(),
                    supplier.vehicleId());
            processHubServicePort.registerSupplierAssignment(ProcessCommunication.succeeded(processId,
                    ProcessType.COLLECT,
                    ServiceType.DELIVERY_OPERATION, startedAt, request,
                    "AssignShipmentSupplierResponse{shipmentId=%s, assigned=true}"
                            .formatted(detail.shipmentId().getValue())));
        } catch (final RuntimeException exception) {
            log.warn("Supplier {} could not be assigned to delivery of shipment {}: {}",
                    supplier.supplierId().value(), detail.shipmentId().getValue(), exception.getMessage());
            processHubServicePort.registerSupplierAssignment(ProcessCommunication.failed(processId, ProcessType.COLLECT,
                    ServiceType.DELIVERY_OPERATION, startedAt, request, exception));
        }
    }
}
