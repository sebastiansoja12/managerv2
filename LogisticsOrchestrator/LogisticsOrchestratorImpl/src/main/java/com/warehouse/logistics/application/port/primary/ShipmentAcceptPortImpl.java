package com.warehouse.logistics.application.port.primary;

import com.warehouse.commonassets.enumeration.ProcessType;
import com.warehouse.commonassets.enumeration.ServiceType;
import com.warehouse.commonassets.identificator.ProcessId;
import com.warehouse.commonassets.identificator.ShipmentId;
import com.warehouse.commonassets.identificator.SupplierCode;
import com.warehouse.commonassets.identificator.TrackingNumber;
import com.warehouse.logistics.application.port.primary.command.ShipmentAcceptRequest;
import com.warehouse.logistics.application.port.primary.result.ShipmentAcceptDetail;
import com.warehouse.logistics.application.port.primary.result.ShipmentAcceptResponse;
import com.warehouse.logistics.application.port.secondary.ProcessHubServicePort;
import com.warehouse.logistics.application.port.secondary.ShipmentAcceptServicePort;
import com.warehouse.logistics.application.port.secondary.SupplierRepository;
import com.warehouse.logistics.domain.vo.ProcessCommunication;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class ShipmentAcceptPortImpl implements ShipmentAcceptPort {

    private static final Logger log = LoggerFactory.getLogger(ShipmentAcceptPortImpl.class);

    private final ShipmentAcceptServicePort shipmentAcceptServicePort;

    private final ProcessHubServicePort processHubServicePort;

    private final SupplierRepository supplierRepository;

    public ShipmentAcceptPortImpl(final ShipmentAcceptServicePort shipmentAcceptServicePort,
                                  final ProcessHubServicePort processHubServicePort,
                                  final SupplierRepository supplierRepository) {
        this.shipmentAcceptServicePort = shipmentAcceptServicePort;
        this.processHubServicePort = processHubServicePort;
        this.supplierRepository = supplierRepository;
    }

    @Override
    public ShipmentAcceptResponse accept(final ShipmentAcceptRequest request) {
        if (request.deliveringSupplierCode() == null
                || !supplierRepository.validBySupplierCode(request.deliveringSupplierCode().value())) {
            final String message = "Courier code is unknown or inactive";
            processHubServicePort.registerShipmentAcceptance(ProcessCommunication.rejected(request.processId(),
                    ProcessType.ACCEPT, ServiceType.LOGISTICS_ORCHESTRATOR, request.toString(), message));
            return new ShipmentAcceptResponse(request.trackingNumbers().stream()
                    .map(trackingNumber -> ShipmentAcceptDetail.failed(trackingNumber, message))
                    .toList());
        }
        return new ShipmentAcceptResponse(request.trackingNumbers()
                .stream()
                .map(trackingNumber -> accept(request.processId(), trackingNumber, request.deliveringSupplierCode()))
                .toList());
    }

	private ShipmentAcceptDetail accept(final ProcessId processId, final TrackingNumber trackingNumber,
			final SupplierCode deliveringSupplierCode) {
        try {
            final ShipmentId shipmentId = shipmentAcceptServicePort.acceptInDepartment(processId,
                    trackingNumber, deliveringSupplierCode);
            log.info("Shipment {} accepted in department", shipmentId.getValue());
            return ShipmentAcceptDetail.accepted(trackingNumber, shipmentId);
        } catch (final RuntimeException exception) {
            log.warn("Shipment with tracking number {} could not be accepted in department: {}",
                    trackingNumber.value(), exception.getMessage());
            return ShipmentAcceptDetail.failed(trackingNumber, exception.getMessage());
        }
    }
}
