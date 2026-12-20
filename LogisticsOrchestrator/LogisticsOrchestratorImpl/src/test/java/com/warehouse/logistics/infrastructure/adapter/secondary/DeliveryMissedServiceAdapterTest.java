package com.warehouse.logistics.infrastructure.adapter.secondary;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import com.warehouse.commonassets.enumeration.DeliveryStatus;
import com.warehouse.commonassets.enumeration.ProcessType;
import com.warehouse.commonassets.enumeration.ServiceType;
import com.warehouse.commonassets.enumeration.SuggestedDeliveryAction;
import com.warehouse.commonassets.identificator.DepartmentCode;
import com.warehouse.commonassets.identificator.ProcessId;
import com.warehouse.commonassets.identificator.SupplierCode;
import com.warehouse.commonassets.identificator.TrackingNumber;
import com.warehouse.deliverymissed.DeliveryMissedService;
import com.warehouse.deliverymissed.dto.DeliveryMissedRequestDto;
import com.warehouse.deliverymissed.dto.DeliveryMissedResponseDto;
import com.warehouse.deliverymissed.dto.DeliveryMissedSuggestionDto;
import com.warehouse.logistics.application.port.primary.command.ShipmentMissedCommand;
import com.warehouse.logistics.application.port.primary.command.ShipmentMissedItem;
import com.warehouse.logistics.application.port.primary.result.ShipmentMissedDetail;
import com.warehouse.logistics.application.port.primary.result.ShipmentMissedResult;
import com.warehouse.logistics.infrastructure.adapter.secondary.mapper.DeliveryMissedDtoMapper;
import com.warehouse.logistics.infrastructure.adapter.secondary.mapper.DeviceInformationDtoMapper;
import com.warehouse.process.ProcessHubEventPublisher;
import com.warehouse.process.infrastructure.event.DeliveryMissedCommunicationEvent;
import com.warehouse.xmlconverter.XmlToStringServiceImpl;

class DeliveryMissedServiceAdapterTest {

    private static final ProcessId PROCESS_ID = new ProcessId(UUID.fromString("7c2d9e3f-4a5b-4c6d-8e7f-9a0b1c2d3e4f"));
    private static final String REQUEST_XML = """
            <?xml version="1.0" encoding="UTF-8" standalone="yes"?>
            <DeliveryMissedRequest>
                <DeliveryMissedDetails>
                    <DeliveryMissedDetail>
                        <TrackingNumber>TRK-1</TrackingNumber>
                        <DeliveryStatus>DELIVERY</DeliveryStatus>
                        <DepartmentCode>KT1</DepartmentCode>
                        <SupplierCode>SUP-01</SupplierCode>
                    </DeliveryMissedDetail>
                </DeliveryMissedDetails>
            </DeliveryMissedRequest>
            """;

    private final DeliveryMissedService deliveryMissedService = mock(DeliveryMissedService.class);
    private final ProcessHubEventPublisher processHubEventPublisher = mock(ProcessHubEventPublisher.class);
    private final DeliveryMissedServiceAdapter adapter = new DeliveryMissedServiceAdapter(deliveryMissedService,
            new DeliveryMissedDtoMapper(mock(DeviceInformationDtoMapper.class)), processHubEventPublisher,
            new XmlToStringServiceImpl());

    @BeforeEach
    void setUp() {
        when(deliveryMissedService.processDeliveryMiss(any())).thenReturn(new DeliveryMissedResponseDto(List.of(
                new DeliveryMissedSuggestionDto(null, new TrackingNumber("TRK-1"),
                        SuggestedDeliveryAction.RETURN_TO_SENDER, 2, 2, null))));
    }

    @Test
    void shouldReturnAttemptNumberAndLimitOfEachShipment() {
        assertEquals(new ShipmentMissedResult(List.of(new ShipmentMissedDetail(new TrackingNumber("TRK-1"), 2, 2))),
                adapter.reportMissed(command()));
    }

    @Test
    void shouldPublishCommunicationWithDeliveryOperation() {
        adapter.reportMissed(command());

        final DeliveryMissedCommunicationEvent event = publishedEvent();
        assertEquals(PROCESS_ID, event.getProcessLogId());
        assertEquals(ServiceType.LOGISTICS_ORCHESTRATOR, event.getServiceType());
        assertEquals(ServiceType.DELIVERY_OPERATION, event.getTargetServiceType());
        assertEquals(ProcessType.MISS, event.getProcessType());
        assertEquals(REQUEST_XML, event.getRequest());
        assertTrue(event.getResponse().contains("<Reported>true</Reported>"));
        assertNull(event.getFaultDescription());
    }

    @Test
    void shouldPassProcessIdToDeliveryOperation() {
        adapter.reportMissed(command());

        final ArgumentCaptor<DeliveryMissedRequestDto> captor = ArgumentCaptor.forClass(DeliveryMissedRequestDto.class);
        verify(deliveryMissedService).processDeliveryMiss(captor.capture());
        assertEquals(PROCESS_ID, captor.getValue().getProcessId());
    }

    @Test
    void shouldPublishFaultAndRethrowWhenDeliveryOperationFails() {
        final IllegalStateException exception = new IllegalStateException("Boom");
        when(deliveryMissedService.processDeliveryMiss(any())).thenThrow(exception);

        assertSame(exception, assertThrows(IllegalStateException.class, () -> adapter.reportMissed(command())));

        final DeliveryMissedCommunicationEvent event = publishedEvent();
        assertEquals(REQUEST_XML, event.getRequest());
        assertNull(event.getResponse());
        assertEquals("Boom", event.getFaultDescription());
    }

    private DeliveryMissedCommunicationEvent publishedEvent() {
        final ArgumentCaptor<DeliveryMissedCommunicationEvent> captor =
                ArgumentCaptor.forClass(DeliveryMissedCommunicationEvent.class);
        verify(processHubEventPublisher).publish(captor.capture());
        return captor.getValue();
    }

    private static ShipmentMissedCommand command() {
        return new ShipmentMissedCommand(PROCESS_ID, null, List.of(new ShipmentMissedItem(new TrackingNumber("TRK-1"),
                new DepartmentCode("KT1"), new SupplierCode("SUP-01"), DeliveryStatus.DELIVERY)));
    }
}
