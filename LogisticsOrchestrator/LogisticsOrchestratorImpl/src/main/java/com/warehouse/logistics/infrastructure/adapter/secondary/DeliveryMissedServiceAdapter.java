package com.warehouse.logistics.infrastructure.adapter.secondary;

import com.warehouse.commonassets.enumeration.ProcessType;
import com.warehouse.commonassets.enumeration.ServiceType;
import com.warehouse.commonassets.identificator.ProcessId;
import com.warehouse.commonassets.identificator.ShipmentId;
import com.warehouse.deliverymissed.DeliveryMissedService;
import com.warehouse.deliverymissed.dto.DeliveryMissedResponseDto;
import com.warehouse.logistics.application.port.primary.command.ShipmentMissedCommand;
import com.warehouse.logistics.application.port.primary.result.ShipmentMissedResult;
import com.warehouse.logistics.application.port.secondary.DeliveryMissedServicePort;
import com.warehouse.logistics.infrastructure.adapter.secondary.api.dto.DeliveryMissedRequestLogDto;
import com.warehouse.logistics.infrastructure.adapter.secondary.api.dto.DeliveryMissedResponseLogDto;
import com.warehouse.logistics.infrastructure.adapter.secondary.mapper.DeliveryMissedDtoMapper;
import com.warehouse.process.ProcessHubEventPublisher;
import com.warehouse.process.infrastructure.event.DeliveryMissedCommunicationEvent;
import com.warehouse.process.infrastructure.event.ServiceCall;
import com.warehouse.xmlconverter.XmlToStringService;

import java.time.Instant;

public class DeliveryMissedServiceAdapter implements DeliveryMissedServicePort {

    private final DeliveryMissedService deliveryMissedService;

    private final DeliveryMissedDtoMapper deliveryMissedDtoMapper;

    private final ProcessHubEventPublisher processHubEventPublisher;

    private final XmlToStringService xmlToStringService;

    public DeliveryMissedServiceAdapter(final DeliveryMissedService deliveryMissedService,
                                        final DeliveryMissedDtoMapper deliveryMissedDtoMapper,
                                        final ProcessHubEventPublisher processHubEventPublisher,
                                        final XmlToStringService xmlToStringService) {
        this.deliveryMissedService = deliveryMissedService;
        this.deliveryMissedDtoMapper = deliveryMissedDtoMapper;
        this.processHubEventPublisher = processHubEventPublisher;
        this.xmlToStringService = xmlToStringService;
    }

    @Override
    public ShipmentMissedResult reportMissed(final ShipmentMissedCommand command) {
        final String request = xmlToStringService.convertToString(new DeliveryMissedRequestLogDto(command));
        final Instant startedAt = Instant.now();
        final DeliveryMissedResponseDto response;
        try {
            response = deliveryMissedService.processDeliveryMiss(deliveryMissedDtoMapper.map(command));
        } catch (final RuntimeException exception) {
            publishCommunication(command.processId(), ServiceCall.failed(startedAt, request, exception));
            throw exception;
        }
        publishCommunication(command.processId(), ServiceCall.succeeded(startedAt, request,
                xmlToStringService.convertToString(new DeliveryMissedResponseLogDto(true))));
        return deliveryMissedDtoMapper.map(response);
    }

    @Override
    public boolean isAttemptLimitReached(final ProcessId processId, final ShipmentId shipmentId) {
        return deliveryMissedService.isAttemptLimitReached(processId, shipmentId);
    }

    private void publishCommunication(final ProcessId processId,
                                      final ServiceCall serviceCall) {
        processHubEventPublisher.publish(new DeliveryMissedCommunicationEvent(processId,
                ServiceType.LOGISTICS_ORCHESTRATOR, ServiceType.DELIVERY_OPERATION, ProcessType.MISS, serviceCall));
    }
}
