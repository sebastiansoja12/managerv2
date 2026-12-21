package com.warehouse.logistics.application.port.primary;

import java.time.Instant;

import com.warehouse.commonassets.enumeration.ProcessType;
import com.warehouse.commonassets.enumeration.ServiceType;
import com.warehouse.commonassets.identificator.ProcessId;
import com.warehouse.commonassets.identificator.ShipmentId;
import com.warehouse.commonassets.identificator.TrackingNumber;
import com.warehouse.logistics.application.port.primary.command.ShipmentAcceptCommand;
import com.warehouse.logistics.application.port.primary.result.ShipmentAcceptDetail;
import com.warehouse.logistics.application.port.primary.result.ShipmentAcceptResult;
import com.warehouse.logistics.application.port.secondary.ProcessHubServicePort;
import com.warehouse.logistics.application.port.secondary.ShipmentAcceptServicePort;
import com.warehouse.logistics.domain.vo.ProcessCommunication;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class ShipmentAcceptPortImpl implements ShipmentAcceptPort {

    private static final Logger log = LoggerFactory.getLogger(ShipmentAcceptPortImpl.class);

    private final ShipmentAcceptServicePort shipmentAcceptServicePort;

    private final ProcessHubServicePort processHubServicePort;

    public ShipmentAcceptPortImpl(final ShipmentAcceptServicePort shipmentAcceptServicePort,
                                  final ProcessHubServicePort processHubServicePort) {
        this.shipmentAcceptServicePort = shipmentAcceptServicePort;
        this.processHubServicePort = processHubServicePort;
    }

    @Override
    public ShipmentAcceptResult accept(final ShipmentAcceptCommand command) {
        return new ShipmentAcceptResult(command.trackingNumbers()
                .stream()
                .map(trackingNumber -> accept(command.processId(), trackingNumber))
                .toList());
    }

    private ShipmentAcceptDetail accept(final ProcessId processId, final TrackingNumber trackingNumber) {
        final String request = "AcceptShipmentInDepartmentRequest{trackingNumber=%s}".formatted(trackingNumber.value());
        final Instant startedAt = Instant.now();
        try {
            final ShipmentId shipmentId = shipmentAcceptServicePort.acceptInDepartment(trackingNumber);
            processHubServicePort.registerShipmentAcceptance(ProcessCommunication.succeeded(processId,
                    ProcessType.ACCEPT, ServiceType.SHIPMENT_MANAGEMENT, startedAt, request,
                    "AcceptShipmentInDepartmentResponse{shipmentId=%s}".formatted(shipmentId.getValue())));
            log.info("Shipment {} accepted in department", shipmentId.getValue());
            return ShipmentAcceptDetail.accepted(trackingNumber, shipmentId);
        } catch (final RuntimeException exception) {
            log.warn("Shipment with tracking number {} could not be accepted in department: {}",
                    trackingNumber.value(), exception.getMessage());
            processHubServicePort.registerShipmentAcceptance(ProcessCommunication.failed(processId,
                    ProcessType.ACCEPT, ServiceType.SHIPMENT_MANAGEMENT, startedAt, request, exception));
            return ShipmentAcceptDetail.failed(trackingNumber, exception.getMessage());
        }
    }
}
