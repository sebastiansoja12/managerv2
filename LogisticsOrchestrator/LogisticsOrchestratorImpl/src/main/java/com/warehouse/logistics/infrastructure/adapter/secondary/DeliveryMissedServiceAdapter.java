package com.warehouse.logistics.infrastructure.adapter.secondary;

import java.time.LocalDateTime;

import com.warehouse.commonassets.enumeration.ProcessType;
import com.warehouse.commonassets.enumeration.ServiceType;
import com.warehouse.commonassets.identificator.ProcessId;
import com.warehouse.deliverymissed.DeliveryMissedService;
import com.warehouse.logistics.application.port.primary.command.ShipmentMissedCommand;
import com.warehouse.logistics.application.port.secondary.DeliveryMissedServicePort;
import com.warehouse.logistics.infrastructure.adapter.secondary.api.dto.DeliveryMissedRequestLogDto;
import com.warehouse.logistics.infrastructure.adapter.secondary.api.dto.DeliveryMissedResponseLogDto;
import com.warehouse.logistics.infrastructure.adapter.secondary.mapper.DeliveryMissedDtoMapper;
import com.warehouse.process.ProcessHubEventPublisher;
import com.warehouse.process.infrastructure.event.DeliveryMissedCommunicationEvent;
import com.warehouse.xmlconverter.XmlToStringService;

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
    public void reportMissed(final ShipmentMissedCommand command) {
        final String request = xmlToStringService.convertToString(new DeliveryMissedRequestLogDto(command));
        try {
            deliveryMissedService.processDeliveryMiss(deliveryMissedDtoMapper.map(command));
        } catch (final RuntimeException exception) {
            publishCommunication(command.processId(), request, null, exception.getMessage());
            throw exception;
        }
        publishCommunication(command.processId(), request,
                xmlToStringService.convertToString(new DeliveryMissedResponseLogDto(true)), null);
    }

    private void publishCommunication(final ProcessId processId, final String request, final String response,
                                      final String faultDescription) {
        processHubEventPublisher.publish(new DeliveryMissedCommunicationEvent(processId,
                ServiceType.LOGISTICS_ORCHESTRATOR, ServiceType.DELIVERY_OPERATION, ProcessType.MISS, LocalDateTime.now(),
                request, response, faultDescription));
    }
}
