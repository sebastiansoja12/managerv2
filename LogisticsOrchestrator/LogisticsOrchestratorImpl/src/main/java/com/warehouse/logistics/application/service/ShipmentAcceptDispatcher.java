package com.warehouse.logistics.application.service;

import java.time.Instant;

import com.warehouse.commonassets.enumeration.ProcessType;
import com.warehouse.commonassets.enumeration.ServiceType;
import com.warehouse.commonassets.identificator.ProcessId;
import com.warehouse.logistics.application.port.primary.command.ShipmentAcceptCommand;
import com.warehouse.logistics.application.port.primary.result.ShipmentAcceptDetail;
import com.warehouse.logistics.application.port.primary.result.ShipmentAcceptResult;
import com.warehouse.logistics.application.port.secondary.AcceptShipmentInDepartmentRequest;
import com.warehouse.logistics.application.port.secondary.ProcessHubServicePort;
import com.warehouse.logistics.application.port.secondary.ShipmentAcceptServicePort;
import com.warehouse.logistics.domain.enumeration.AcceptFailureReason;
import com.warehouse.logistics.domain.vo.ProcessCommunication;
import com.warehouse.logistics.domain.vo.SupplierAssignment;
import com.warehouse.xmlconverter.ObjectConvertToStringService;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class ShipmentAcceptDispatcher {

    private static final Logger log = LoggerFactory.getLogger(ShipmentAcceptDispatcher.class);

    private final ShipmentAcceptServicePort shipmentAcceptServicePort;

    private final ProcessHubServicePort processHubServicePort;

    private final ObjectConvertToStringService objectConvertToStringService;

    public ShipmentAcceptDispatcher(final ShipmentAcceptServicePort shipmentAcceptServicePort,
                                    final ProcessHubServicePort processHubServicePort,
                                    final ObjectConvertToStringService objectConvertToStringService) {
        this.shipmentAcceptServicePort = shipmentAcceptServicePort;
        this.processHubServicePort = processHubServicePort;
        this.objectConvertToStringService = objectConvertToStringService;
    }

    public ShipmentAcceptResult accept(final ShipmentAcceptCommand command) {
        return new ShipmentAcceptResult(command.trackingNumbers()
                .stream()
                .map(trackingNumber -> accept(command.processId(),
                        new AcceptShipmentInDepartmentRequest(trackingNumber, null, null)))
                .toList());
    }

    public ShipmentAcceptResult acceptFromCourier(final ShipmentAcceptCommand command,
                                                  final SupplierAssignment courier) {
        return new ShipmentAcceptResult(command.trackingNumbers()
                .stream()
                .map(trackingNumber -> accept(command.processId(), new AcceptShipmentInDepartmentRequest(
                        trackingNumber, courier.supplierId(), courier.vehicleId())))
                .toList());
    }

    public ShipmentAcceptResult reject(final ShipmentAcceptCommand command, final AcceptFailureReason reason) {
        log.warn("Process {} accepted no shipments in department: {}", command.processId().value(), reason.message());
        processHubServicePort.registerShipmentAcceptance(ProcessCommunication.rejected(command.processId(),
                ProcessType.ACCEPT, ServiceType.LOGISTICS_ORCHESTRATOR,
                objectConvertToStringService.convertToString(command), reason.message()));
        return new ShipmentAcceptResult(command.trackingNumbers()
                .stream()
                .map(trackingNumber -> ShipmentAcceptDetail.rejected(trackingNumber, reason))
                .toList());
    }

    private ShipmentAcceptDetail accept(final ProcessId processId, final AcceptShipmentInDepartmentRequest acceptance) {
        final String request = objectConvertToStringService.convertToString(acceptance);
        final Instant startedAt = Instant.now();
        try {
            final ShipmentAcceptDetail accepted = ShipmentAcceptDetail.accepted(acceptance.trackingNumber(),
                    shipmentAcceptServicePort.acceptInDepartment(acceptance));
            processHubServicePort.registerShipmentAcceptance(ProcessCommunication.succeeded(processId,
                    ProcessType.ACCEPT, ServiceType.SHIPMENT_MANAGEMENT, startedAt, request,
                    objectConvertToStringService.convertToString(accepted)));
            log.info("Shipment {} accepted in department", accepted.shipmentId().getValue());
            return accepted;
        } catch (final RuntimeException exception) {
            log.warn("Shipment with tracking number {} could not be accepted in department: {}",
                    acceptance.trackingNumber().value(), exception.getMessage());
            processHubServicePort.registerShipmentAcceptance(ProcessCommunication.failed(processId,
                    ProcessType.ACCEPT, ServiceType.SHIPMENT_MANAGEMENT, startedAt, request, exception));
            return ShipmentAcceptDetail.failed(acceptance.trackingNumber(), exception.getMessage());
        }
    }
}
