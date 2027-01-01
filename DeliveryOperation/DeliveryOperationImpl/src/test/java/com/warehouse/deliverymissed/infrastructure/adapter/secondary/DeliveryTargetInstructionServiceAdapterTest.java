package com.warehouse.deliverymissed.infrastructure.adapter.secondary;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import com.warehouse.commonassets.enumeration.ProcessType;
import com.warehouse.commonassets.enumeration.ServiceType;
import com.warehouse.commonassets.enumeration.delivery.DeliveryStatus;
import com.warehouse.commonassets.enumeration.delivery.DeliveryTargetType;
import com.warehouse.commonassets.exception.ProblemCode;
import com.warehouse.commonassets.exception.ProblemDetailsException;
import com.warehouse.commonassets.identificator.DeliveryId;
import com.warehouse.commonassets.identificator.ProcessId;
import com.warehouse.commonassets.identificator.ShipmentId;
import com.warehouse.delivery.api.DeliveryApiService;
import com.warehouse.delivery.api.dto.DeliveryConditionsDto;
import com.warehouse.delivery.api.dto.DeliveryDto;
import com.warehouse.delivery.api.dto.DeliveryTargetDto;
import com.warehouse.deliverymissed.domain.enumeration.DeliveryInstruction;
import com.warehouse.deliverymissed.domain.vo.DeliveryMissedInstruction;
import com.warehouse.process.ProcessHubEventPublisher;
import com.warehouse.process.infrastructure.event.DeliveryInstructionCommunicationEvent;
import com.warehouse.xmlconverter.ObjectConvertToStringService;

class DeliveryTargetInstructionServiceAdapterTest {

    private static final ProcessId PROCESS_ID = new ProcessId(UUID.randomUUID());
    private static final ShipmentId SHIPMENT_ID = new ShipmentId(1L);
    private static final DeliveryTargetDto TARGET = new DeliveryTargetDto(DeliveryTargetType.SHIPMENT, "1");

    private final DeliveryApiService deliveryApiService = mock(DeliveryApiService.class);
    private final ProcessHubEventPublisher processHubEventPublisher = mock(ProcessHubEventPublisher.class);
    private final DeliveryTargetInstructionServiceAdapter deliveryTargetInstructionServiceAdapter =
            new DeliveryTargetInstructionServiceAdapter(deliveryApiService, processHubEventPublisher,
                    new ObjectConvertToStringService());

    @Test
    void shouldProposeDeliveryDateWhenDeliveryIsPlannedInFuture() {
        final LocalDateTime plannedAt = LocalDateTime.now().plusDays(2);
        when(deliveryApiService.getLatestDelivery(TARGET))
                .thenReturn(delivery("Leave at the reception", plannedAt));

        final Map<ShipmentId, DeliveryMissedInstruction> instructions =
                deliveryTargetInstructionServiceAdapter.getDeliveryInstructions(PROCESS_ID, List.of(SHIPMENT_ID));

        assertEquals(Map.of(SHIPMENT_ID, new DeliveryMissedInstruction(DeliveryInstruction.NO_DELIVERY,
                "Leave at the reception", SHIPMENT_ID, plannedAt.atZone(ZoneId.systemDefault()).toInstant())),
                instructions);
    }

    @Test
    void shouldNotProposeDeliveryDateWhenPlannedDateHasPassed() {
        when(deliveryApiService.getLatestDelivery(TARGET))
                .thenReturn(delivery(null, LocalDateTime.now().minusHours(1)));

        final Map<ShipmentId, DeliveryMissedInstruction> instructions =
                deliveryTargetInstructionServiceAdapter.getDeliveryInstructions(PROCESS_ID, List.of(SHIPMENT_ID));

        assertEquals(Map.of(SHIPMENT_ID, new DeliveryMissedInstruction(DeliveryInstruction.NO_DELIVERY, "",
                SHIPMENT_ID, null)), instructions);
    }

    @Test
    void shouldPublishCommunicationWithLogisticsOrchestrator() {
        when(deliveryApiService.getLatestDelivery(TARGET))
                .thenReturn(delivery("Leave at the reception", null));

        deliveryTargetInstructionServiceAdapter.getDeliveryInstructions(PROCESS_ID, List.of(SHIPMENT_ID));

        final DeliveryInstructionCommunicationEvent event = publishedEvent();
        assertEquals(PROCESS_ID, event.getProcessLogId());
        assertEquals(ServiceType.DELIVERY_OPERATION, event.getServiceType());
        assertEquals(ServiceType.LOGISTICS_ORCHESTRATOR, event.getTargetServiceType());
        assertEquals(ProcessType.MISS, event.getProcessType());
        assertNotNull(event.getRequest());
        assertNotNull(event.getResponse());
        assertNull(event.getFaultDescription());
    }

    @Test
    void shouldSkipShipmentWithoutDeliveryAndPublishFault() {
        when(deliveryApiService.getLatestDelivery(TARGET))
                .thenThrow(new ProblemDetailsException(ProblemCode.DELIVERY_NOT_FOUND, 404, "Delivery not found"));

        final Map<ShipmentId, DeliveryMissedInstruction> instructions =
                deliveryTargetInstructionServiceAdapter.getDeliveryInstructions(PROCESS_ID, List.of(SHIPMENT_ID));

        assertEquals(Map.of(), instructions);
        final DeliveryInstructionCommunicationEvent event = publishedEvent();
        assertNull(event.getResponse());
        assertEquals("Delivery not found", event.getFaultDescription());
    }

    @Test
    void shouldPropagateOtherDeliveryFailuresAndPublishFault() {
        when(deliveryApiService.getLatestDelivery(TARGET))
                .thenThrow(new ProblemDetailsException(ProblemCode.ACCESS_DENIED, 403, "Access denied"));

        assertThrows(ProblemDetailsException.class,
                () -> deliveryTargetInstructionServiceAdapter.getDeliveryInstructions(PROCESS_ID, List.of(SHIPMENT_ID)));

        assertEquals("Access denied", publishedEvent().getFaultDescription());
    }

    private DeliveryInstructionCommunicationEvent publishedEvent() {
        final ArgumentCaptor<DeliveryInstructionCommunicationEvent> captor =
                ArgumentCaptor.forClass(DeliveryInstructionCommunicationEvent.class);
        verify(processHubEventPublisher).publish(captor.capture());
        return captor.getValue();
    }

    private static DeliveryDto delivery(final String instructions, final LocalDateTime plannedAt) {
        return new DeliveryDto(new DeliveryId("DLV-1"), TARGET, DeliveryStatus.IN_PROGRESS, null, null, null, null,
                null, new DeliveryConditionsDto(false, instructions, plannedAt), null, null, List.of());
    }
}
