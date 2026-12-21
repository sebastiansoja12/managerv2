package com.warehouse.deliveryhandover.infrastructure.adapter.secondary;

import java.time.Instant;

import com.warehouse.commonassets.enumeration.ProcessType;
import com.warehouse.commonassets.enumeration.ServiceType;
import com.warehouse.commonassets.identificator.ProcessId;
import com.warehouse.deliveryhandover.application.port.secondary.ProcessHubServicePort;
import com.warehouse.deliveryhandover.domain.enumeration.HandoverFailureReason;
import com.warehouse.deliveryhandover.domain.vo.HandoverShipment;
import com.warehouse.process.ProcessHubEventPublisher;
import com.warehouse.process.infrastructure.event.ServiceCall;
import com.warehouse.process.infrastructure.event.ShipmentHandoverRejectionCommunicationEvent;
import com.warehouse.xmlconverter.ObjectConvertToStringService;

public class ProcessHubServiceAdapter implements ProcessHubServicePort {

    private final ProcessHubEventPublisher processHubEventPublisher;

    private final ObjectConvertToStringService objectConvertToStringService;

    public ProcessHubServiceAdapter(final ProcessHubEventPublisher processHubEventPublisher,
                                    final ObjectConvertToStringService objectConvertToStringService) {
        this.processHubEventPublisher = processHubEventPublisher;
        this.objectConvertToStringService = objectConvertToStringService;
    }

    @Override
    public void registerHandoverRejection(final ProcessId processId, final HandoverShipment shipment,
                                          final HandoverFailureReason failureReason) {
        processHubEventPublisher.publish(new ShipmentHandoverRejectionCommunicationEvent(
                processId,
                ServiceType.DELIVERY_OPERATION,
                ServiceType.DELIVERY_OPERATION,
                ProcessType.HANDOVER,
                ServiceCall.recorded(Instant.now(), objectConvertToStringService.convertToString(shipment), null,
                        failureReason.message())));
    }
}
