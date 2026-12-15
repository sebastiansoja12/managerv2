package com.warehouse.deliverymissed.infrastructure.adapter.secondary;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

import com.warehouse.commonassets.enumeration.ProcessType;
import com.warehouse.commonassets.enumeration.ServiceType;
import com.warehouse.commonassets.exception.ProblemCode;
import com.warehouse.commonassets.exception.ProblemDetailsException;
import com.warehouse.commonassets.identificator.ProcessId;
import com.warehouse.commonassets.identificator.ShipmentId;
import com.warehouse.deliverymissed.application.port.secondary.DeliveryInstructionServicePort;
import com.warehouse.deliverymissed.domain.enumeration.DeliveryInstruction;
import com.warehouse.deliverymissed.domain.vo.DeliveryMissedInstruction;
import com.warehouse.deliverymissed.infrastructure.adapter.secondary.api.DeliveryInstructionRequestDto;
import com.warehouse.logisticsdelivery.api.DeliveryManagementApiService;
import com.warehouse.logisticsdelivery.api.dto.DeliveryDetailsDto;
import com.warehouse.process.ProcessHubEventPublisher;
import com.warehouse.process.infrastructure.event.DeliveryInstructionCommunicationEvent;
import com.warehouse.xmlconverter.ObjectConvertToStringService;

public class DeliveryInstructionServiceAdapter implements DeliveryInstructionServicePort {

    private final DeliveryManagementApiService deliveryManagementApiService;
    private final ProcessHubEventPublisher processHubEventPublisher;
    private final ObjectConvertToStringService objectConvertToStringService;

    public DeliveryInstructionServiceAdapter(final DeliveryManagementApiService deliveryManagementApiService,
                                             final ProcessHubEventPublisher processHubEventPublisher,
                                             final ObjectConvertToStringService objectConvertToStringService) {
        this.deliveryManagementApiService = deliveryManagementApiService;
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
            final DeliveryDetailsDto delivery;
            try {
                delivery = this.deliveryManagementApiService.findDeliveryByShipment(shipmentId);
            } catch (final RuntimeException exception) {
                publishCommunication(processId, requestLog, null, exception.getMessage());
                if (exception instanceof ProblemDetailsException problem
                        && problem.getCode() == ProblemCode.DELIVERY_NOT_FOUND) {
                    continue;
                }
                throw exception;
            }
            publishCommunication(processId, requestLog, objectConvertToStringService.convertToString(delivery), null);
            final LocalDateTime plannedAt = delivery.plannedAt();
            instructions.put(shipmentId, new DeliveryMissedInstruction(DeliveryInstruction.NO_DELIVERY,
                    Objects.requireNonNullElse(delivery.instructions(), ""), shipmentId,
                    plannedAt != null && plannedAt.isAfter(now)
                            ? plannedAt.atZone(ZoneId.systemDefault()).toInstant()
                            : null));
        }
        return instructions;
    }

    private void publishCommunication(final ProcessId processId,
                                      final String requestLog,
                                      final String responseLog,
                                      final String faultDescription) {
        processHubEventPublisher.publish(new DeliveryInstructionCommunicationEvent(
                processId,
                ServiceType.DELIVERY_OPERATION,
                ServiceType.LOGISTICS_ORCHESTRATOR,
                ProcessType.MISS,
                LocalDateTime.now(),
                requestLog,
                responseLog,
                faultDescription));
    }
}
