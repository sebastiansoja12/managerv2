package com.warehouse.logistics.infrastructure.adapter.secondary;

import java.time.Instant;

import com.warehouse.commonassets.enumeration.ProcessType;
import com.warehouse.commonassets.enumeration.ServiceType;
import com.warehouse.commonassets.identificator.ProcessId;
import com.warehouse.deliveryreject.DeliveryRejectService;
import com.warehouse.logistics.application.port.primary.command.ShipmentRejectCommand;
import com.warehouse.logistics.application.port.primary.result.ShipmentRejectResult;
import com.warehouse.logistics.application.port.secondary.DeliveryRejectServicePort;
import com.warehouse.logistics.infrastructure.adapter.secondary.api.dto.DeliveryRejectRequestLogDto;
import com.warehouse.logistics.infrastructure.adapter.secondary.api.dto.DeliveryRejectResponseLogDto;
import com.warehouse.logistics.infrastructure.adapter.secondary.mapper.DeliveryRejectDtoMapper;
import com.warehouse.process.ProcessHubEventPublisher;
import com.warehouse.process.infrastructure.event.ServiceCall;
import com.warehouse.process.infrastructure.event.DeliveryRejectCommunicationEvent;
import com.warehouse.xmlconverter.XmlToStringService;

public class DeliveryRejectServiceAdapter implements DeliveryRejectServicePort {

    private final DeliveryRejectService deliveryRejectService;

    private final DeliveryRejectDtoMapper deliveryRejectDtoMapper;

    private final ProcessHubEventPublisher processHubEventPublisher;

    private final XmlToStringService xmlToStringService;

    public DeliveryRejectServiceAdapter(final DeliveryRejectService deliveryRejectService,
                                        final DeliveryRejectDtoMapper deliveryRejectDtoMapper,
                                        final ProcessHubEventPublisher processHubEventPublisher,
                                        final XmlToStringService xmlToStringService) {
        this.deliveryRejectService = deliveryRejectService;
        this.deliveryRejectDtoMapper = deliveryRejectDtoMapper;
        this.processHubEventPublisher = processHubEventPublisher;
        this.xmlToStringService = xmlToStringService;
    }

    @Override
    public ShipmentRejectResult reject(final ShipmentRejectCommand command) {
        final Instant startedAt = Instant.now();
        final String request = xmlToStringService.convertToString(new DeliveryRejectRequestLogDto(command));
        final ShipmentRejectResult result;
        try {
            result = deliveryRejectDtoMapper.map(
                    deliveryRejectService.processDeliveryReject(deliveryRejectDtoMapper.map(command)));
        } catch (final RuntimeException exception) {
            publishCommunication(command.processId(), ServiceCall.failed(startedAt, request, exception));
            throw exception;
        }
        publishCommunication(command.processId(), ServiceCall.responded(startedAt, request,
                xmlToStringService.convertToString(new DeliveryRejectResponseLogDto(result)),
                        result.failureDescription()));
        return result;
    }

    private void publishCommunication(final ProcessId processId, final ServiceCall serviceCall) {
        processHubEventPublisher.publish(new DeliveryRejectCommunicationEvent(processId,
                ServiceType.LOGISTICS_ORCHESTRATOR, ServiceType.DELIVERY_OPERATION, ProcessType.REJECT, serviceCall));
    }
}
