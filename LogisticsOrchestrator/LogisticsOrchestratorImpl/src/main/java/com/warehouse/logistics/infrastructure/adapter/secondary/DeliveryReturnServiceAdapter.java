package com.warehouse.logistics.infrastructure.adapter.secondary;

import java.time.Instant;

import com.warehouse.commonassets.enumeration.ProcessType;
import com.warehouse.commonassets.enumeration.ServiceType;
import com.warehouse.commonassets.identificator.ProcessId;
import com.warehouse.deliveryreturn.infrastructure.api.DeliveryReturnService;
import com.warehouse.logistics.application.port.primary.command.ShipmentReturnCommand;
import com.warehouse.logistics.application.port.primary.result.ShipmentReturnResult;
import com.warehouse.logistics.application.port.secondary.DeliveryReturnServicePort;
import com.warehouse.logistics.infrastructure.adapter.secondary.api.dto.DeliveryReturnRequestLogDto;
import com.warehouse.logistics.infrastructure.adapter.secondary.api.dto.DeliveryReturnResponseLogDto;
import com.warehouse.logistics.infrastructure.adapter.secondary.mapper.DeliveryReturnDtoMapper;
import com.warehouse.process.ProcessHubEventPublisher;
import com.warehouse.process.infrastructure.event.ServiceCall;
import com.warehouse.process.infrastructure.event.DeliveryReturnCommunicationEvent;
import com.warehouse.xmlconverter.XmlToStringService;

public class DeliveryReturnServiceAdapter implements DeliveryReturnServicePort {

    private final DeliveryReturnService deliveryReturnService;

    private final DeliveryReturnDtoMapper deliveryReturnDtoMapper;

    private final ProcessHubEventPublisher processHubEventPublisher;

    private final XmlToStringService xmlToStringService;

    public DeliveryReturnServiceAdapter(final DeliveryReturnService deliveryReturnService,
                                        final DeliveryReturnDtoMapper deliveryReturnDtoMapper,
                                        final ProcessHubEventPublisher processHubEventPublisher,
                                        final XmlToStringService xmlToStringService) {
        this.deliveryReturnService = deliveryReturnService;
        this.deliveryReturnDtoMapper = deliveryReturnDtoMapper;
        this.processHubEventPublisher = processHubEventPublisher;
        this.xmlToStringService = xmlToStringService;
    }

    @Override
    public ShipmentReturnResult returnShipments(final ShipmentReturnCommand command) {
        final Instant startedAt = Instant.now();
        final String request = xmlToStringService.convertToString(new DeliveryReturnRequestLogDto(command));
        final ShipmentReturnResult result;
        try {
            result = deliveryReturnDtoMapper.map(
                    deliveryReturnService.processDeliveryReturn(deliveryReturnDtoMapper.map(command)));
        } catch (final RuntimeException exception) {
            publishCommunication(command.processId(), ServiceCall.failed(startedAt, request, exception));
            throw exception;
        }
        publishCommunication(command.processId(), ServiceCall.responded(startedAt, request,
                xmlToStringService.convertToString(new DeliveryReturnResponseLogDto(result)),
                        result.failureDescription()));
        return result;
    }

    private void publishCommunication(final ProcessId processId, final ServiceCall serviceCall) {
        processHubEventPublisher.publish(new DeliveryReturnCommunicationEvent(processId,
                ServiceType.LOGISTICS_ORCHESTRATOR, ServiceType.DELIVERY_OPERATION, ProcessType.RETURN, serviceCall));
    }
}
