package com.warehouse.logistics.application.service;

import java.time.Instant;

import com.warehouse.commonassets.enumeration.ProcessType;
import com.warehouse.commonassets.enumeration.ServiceType;
import com.warehouse.commonassets.identificator.ProcessId;
import com.warehouse.logistics.application.port.primary.command.DeliveryCollectRequest;
import com.warehouse.logistics.application.port.primary.result.DeliveryCollectResponse;
import com.warehouse.logistics.application.port.primary.result.ShipmentCollectDetail;
import com.warehouse.logistics.application.port.secondary.AssignShipmentSupplierRequest;
import com.warehouse.logistics.application.port.secondary.DeliveryCollectServicePort;
import com.warehouse.logistics.application.port.secondary.DeliveryServicePort;
import com.warehouse.logistics.application.port.secondary.ProcessHubServicePort;
import com.warehouse.logistics.domain.vo.ProcessCommunication;
import com.warehouse.logistics.domain.vo.SupplierAssignment;
import com.warehouse.xmlconverter.ObjectConvertToStringService;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class ShipmentCollectDispatcher {

    private static final Logger log = LoggerFactory.getLogger(ShipmentCollectDispatcher.class);

    private final DeliveryCollectServicePort deliveryCollectServicePort;

    private final DeliveryServicePort deliveryServicePort;

    private final ProcessHubServicePort processHubServicePort;

    private final ObjectConvertToStringService objectConvertToStringService;

    public ShipmentCollectDispatcher(final DeliveryCollectServicePort deliveryCollectServicePort,
                                     final DeliveryServicePort deliveryServicePort,
                                     final ProcessHubServicePort processHubServicePort,
                                     final ObjectConvertToStringService objectConvertToStringService) {
        this.deliveryCollectServicePort = deliveryCollectServicePort;
        this.deliveryServicePort = deliveryServicePort;
        this.processHubServicePort = processHubServicePort;
        this.objectConvertToStringService = objectConvertToStringService;
    }

    public DeliveryCollectResponse collect(final DeliveryCollectRequest deliveryCollectRequest) {
        final Instant startedAt = Instant.now();
        final String request = objectConvertToStringService.convertToString(deliveryCollectRequest);
        try {
            final DeliveryCollectResponse response = deliveryCollectServicePort.collect(deliveryCollectRequest);
            final long collected = response.details().stream().filter(ShipmentCollectDetail::collected).count();
            processHubServicePort.registerDeliveryCollect(ProcessCommunication.succeeded(deliveryCollectRequest.processId(),
                    ProcessType.COLLECT, ServiceType.DELIVERY_OPERATION, startedAt, request,
                    "DeliveryCollectResponse{collected=%d, failed=%d}"
                            .formatted(collected, response.details().size() - collected)));
            return response;
        } catch (final RuntimeException exception) {
            processHubServicePort.registerDeliveryCollect(ProcessCommunication.failed(deliveryCollectRequest.processId(),
                    ProcessType.COLLECT, ServiceType.DELIVERY_OPERATION, startedAt, request, exception));
            throw exception;
        }
    }

    public void assignSupplier(final ProcessId processId,
                               final ShipmentCollectDetail detail,
                               final SupplierAssignment supplier) {
        final Instant startedAt = Instant.now();
        final AssignShipmentSupplierRequest assignShipmentSupplierRequest = new AssignShipmentSupplierRequest(
                detail.shipmentId(), supplier.supplierId(), supplier.vehicleId());
        final String request = objectConvertToStringService.convertToString(assignShipmentSupplierRequest);
        try {
            deliveryServicePort.assignShipmentSupplier(assignShipmentSupplierRequest);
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
