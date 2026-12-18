package com.warehouse.deliveryhandover.infrastructure.adapter.secondary;

import java.time.Instant;

import com.warehouse.commonassets.enumeration.ProcessType;
import com.warehouse.commonassets.enumeration.ServiceType;
import com.warehouse.commonassets.identificator.ProcessId;
import com.warehouse.commonassets.identificator.ShipmentId;
import com.warehouse.deliveryhandover.application.port.secondary.HandoverTokenServicePort;
import com.warehouse.deliveryhandover.domain.enumeration.HandoverTokenCheck;
import com.warehouse.deliveryhandover.domain.vo.HandoverCode;
import com.warehouse.deliveryhandover.infrastructure.adapter.secondary.api.HandoverTokenVerificationRequestLogDto;
import com.warehouse.deliveryhandover.infrastructure.adapter.secondary.api.HandoverTokenVerificationResponseLogDto;
import com.warehouse.process.ProcessHubEventPublisher;
import com.warehouse.process.infrastructure.event.HandoverTokenVerificationCommunicationEvent;
import com.warehouse.process.infrastructure.event.ServiceCall;
import com.warehouse.xmlconverter.ObjectConvertToStringService;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class HandoverTokenServiceMockAdapter implements HandoverTokenServicePort {

    private static final Logger log = LoggerFactory.getLogger(HandoverTokenServiceMockAdapter.class);

    private final ProcessHubEventPublisher processHubEventPublisher;

    private final ObjectConvertToStringService objectConvertToStringService;

    public HandoverTokenServiceMockAdapter(final ProcessHubEventPublisher processHubEventPublisher,
                                           final ObjectConvertToStringService objectConvertToStringService) {
        this.processHubEventPublisher = processHubEventPublisher;
        this.objectConvertToStringService = objectConvertToStringService;
    }

    @Override
    public HandoverTokenCheck redeem(final ProcessId processId,
                                     final ShipmentId shipmentId,
                                     final HandoverCode code,
                                     final boolean registeredOffline) {
        final HandoverTokenVerificationRequestLogDto request = new HandoverTokenVerificationRequestLogDto(
                processId, shipmentId, code != null, registeredOffline);
        final HandoverTokenVerificationResponseLogDto response = new HandoverTokenVerificationResponseLogDto(
                HandoverTokenCheck.CONFIRMED, registeredOffline);
        publishCommunication(processId, ServiceCall.succeeded(Instant.now(),
                objectConvertToStringService.convertToString(request),
                objectConvertToStringService.convertToString(response)));
        return response.result();
    }

    private void publishCommunication(final ProcessId processId, final ServiceCall serviceCall) {
        try {
            processHubEventPublisher.publish(new HandoverTokenVerificationCommunicationEvent(
                    processId,
                    ServiceType.DELIVERY_OPERATION,
                    ServiceType.DELIVERY_PROTECTION,
                    ProcessType.HANDOVER,
                    serviceCall));
        } catch (final RuntimeException exception) {
            log.warn("Process log entry for the mocked handover code check in process {} could not be published: {}",
                    processId.value(), exception.getClass().getSimpleName());
        }
    }
}
