package com.warehouse.deliverymissed.infrastructure.adapter.secondary;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

import com.warehouse.commonassets.enumeration.ProcessType;
import com.warehouse.commonassets.enumeration.ServiceType;
import com.warehouse.commonassets.enumeration.delivery.DeliveryTargetType;
import com.warehouse.commonassets.exception.ProblemCode;
import com.warehouse.commonassets.exception.ProblemDetailsException;
import com.warehouse.commonassets.identificator.ProcessId;
import com.warehouse.commonassets.identificator.ShipmentId;
import com.warehouse.delivery.api.DeliveryApiService;
import com.warehouse.delivery.api.dto.DeliveryDto;
import com.warehouse.delivery.api.dto.DeliveryTargetDto;
import com.warehouse.deliverymissed.application.port.secondary.DeliveryInstructionServicePort;
import com.warehouse.deliverymissed.domain.enumeration.DeliveryInstruction;
import com.warehouse.deliverymissed.domain.vo.DeliveryMissedInstruction;
import com.warehouse.deliverymissed.infrastructure.adapter.secondary.api.DeliveryInstructionRequestDto;
import com.warehouse.process.ProcessHubEventPublisher;
import com.warehouse.process.infrastructure.event.ServiceCall;
import com.warehouse.process.infrastructure.event.DeliveryInstructionCommunicationEvent;
import com.warehouse.xmlconverter.ObjectConvertToStringService;

public class DeliveryTargetInstructionServiceAdapter implements DeliveryInstructionServicePort {

    private final DeliveryApiService deliveryApiService;
    private final ProcessHubEventPublisher processHubEventPublisher;
    private final ObjectConvertToStringService objectConvertToStringService;

    public DeliveryTargetInstructionServiceAdapter(final DeliveryApiService deliveryApiService,
                                                   final ProcessHubEventPublisher processHubEventPublisher,
                                                   final ObjectConvertToStringService objectConvertToStringService) {
        this.deliveryApiService = deliveryApiService;
        this.processHubEventPublisher = processHubEventPublisher;
        this.objectConvertToStringService = objectConvertToStringService;
    }

    @Override
    public Map<ShipmentId, DeliveryMissedInstruction> getDeliveryInstructions(final ProcessId processId,
                                                                              final Collection<ShipmentId> shipmentIds) {
        final Map<ShipmentId, DeliveryMissedInstruction> instructions = new HashMap<>();
        final LocalDateTime now = LocalDateTime.now();
        for (final ShipmentId shipmentId : shipmentIds) {
            final String requestLog = objectConvertToStringService.convertToString(
                    new DeliveryInstructionRequestDto(shipmentId));
            final DeliveryDto delivery;
            final Instant startedAt = Instant.now();
            try {
                delivery = this.deliveryApiService.getLatestDelivery(
                        new DeliveryTargetDto(DeliveryTargetType.SHIPMENT, shipmentId.getValue().toString()));
            } catch (final RuntimeException exception) {
                publishCommunication(processId, ServiceCall.failed(startedAt, requestLog, exception));
                if (exception instanceof ProblemDetailsException problem
                        && problem.getCode() == ProblemCode.DELIVERY_NOT_FOUND) {
                    continue;
                }
                throw exception;
            }
            publishCommunication(processId, ServiceCall.succeeded(startedAt, requestLog,
                    objectConvertToStringService.convertToString(delivery)));
            final LocalDateTime plannedAt = delivery.conditions().plannedAt();
            instructions.put(shipmentId, new DeliveryMissedInstruction(DeliveryInstruction.NO_DELIVERY,
                    Objects.requireNonNullElse(delivery.conditions().instructions(), ""), shipmentId,
                    plannedAt != null && plannedAt.isAfter(now)
                            ? plannedAt.atZone(ZoneId.systemDefault()).toInstant()
                            : null));
        }
        return instructions;
    }

    private void publishCommunication(final ProcessId processId,
                                      final ServiceCall serviceCall) {
        processHubEventPublisher.publish(new DeliveryInstructionCommunicationEvent(
                processId,
                ServiceType.DELIVERY_OPERATION,
                ServiceType.LOGISTICS_ORCHESTRATOR,
                ProcessType.MISS,
                serviceCall));
    }
}
