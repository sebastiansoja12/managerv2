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

import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import com.warehouse.commonassets.enumeration.DeliveryStatus;
import com.warehouse.commonassets.enumeration.ProcessType;
import com.warehouse.commonassets.enumeration.ServiceType;
import com.warehouse.commonassets.identificator.DepartmentCode;
import com.warehouse.commonassets.identificator.ProcessId;
import com.warehouse.commonassets.identificator.SupplierCode;
import com.warehouse.commonassets.identificator.TrackingNumber;
import com.warehouse.deliveryreject.DeliveryRejectService;
import com.warehouse.deliveryreject.dto.DeliveryRejectResponseDetailsDto;
import com.warehouse.deliveryreject.dto.response.DeliveryRejectResponseDto;
import com.warehouse.logistics.application.port.primary.command.ShipmentRejectCommand;
import com.warehouse.logistics.application.port.primary.command.ShipmentRejectItem;
import com.warehouse.logistics.domain.vo.RejectReason;
import com.warehouse.logistics.infrastructure.adapter.secondary.mapper.DeliveryRejectDtoMapper;
import com.warehouse.logistics.infrastructure.adapter.secondary.mapper.DeviceInformationDtoMapper;
import com.warehouse.process.ProcessHubEventPublisher;
import com.warehouse.process.infrastructure.event.DeliveryRejectCommunicationEvent;
import com.warehouse.xmlconverter.XmlToStringServiceImpl;

class DeliveryRejectServiceAdapterTest {

    private static final ProcessId PROCESS_ID = new ProcessId(UUID.fromString("7c2d9e3f-4a5b-4c6d-8e7f-9a0b1c2d3e4f"));
    private static final String REQUEST_XML = """
            <?xml version="1.0" encoding="UTF-8" standalone="yes"?>
            <DeliveryRejectRequest>
                <DeliveryRejectDetails>
                    <DeliveryRejectDetail>
                        <TrackingNumber>TRK-1</TrackingNumber>
                        <DeliveryStatus>REJECTED</DeliveryStatus>
                        <DepartmentCode>KT1</DepartmentCode>
                        <SupplierCode>SUP-01</SupplierCode>
                        <RejectReason>Damaged</RejectReason>
                    </DeliveryRejectDetail>
                </DeliveryRejectDetails>
            </DeliveryRejectRequest>
            """;

    private final DeliveryRejectService deliveryRejectService = mock(DeliveryRejectService.class);
    private final ProcessHubEventPublisher processHubEventPublisher = mock(ProcessHubEventPublisher.class);
    private final DeliveryRejectServiceAdapter adapter = new DeliveryRejectServiceAdapter(deliveryRejectService,
            new DeliveryRejectDtoMapper(mock(DeviceInformationDtoMapper.class)), processHubEventPublisher,
            new XmlToStringServiceImpl());

    @Test
    void shouldPublishCommunicationWithDeliveryOperation() {
        when(deliveryRejectService.processDeliveryReject(any())).thenReturn(new DeliveryRejectResponseDto(List.of(
                new DeliveryRejectResponseDetailsDto(null, null, null, null, null, null, false, "Already delivered",
                        new TrackingNumber("TRK-1"), null)), null));

        adapter.reject(command());

        final DeliveryRejectCommunicationEvent event = publishedEvent();
        assertEquals(PROCESS_ID, event.getProcessLogId());
        assertEquals(ServiceType.LOGISTICS_ORCHESTRATOR, event.getServiceType());
        assertEquals(ServiceType.DELIVERY_OPERATION, event.getTargetServiceType());
        assertEquals(ProcessType.REJECT, event.getProcessType());
        assertEquals(REQUEST_XML, event.getRequest());
        assertTrue(event.getResponse().contains("<Success>false</Success>"));
        assertTrue(event.getResponse().contains("<ErrorMessage>Already delivered</ErrorMessage>"));
        assertEquals("Already delivered", event.getFaultDescription());
    }

    @Test
    void shouldPublishFaultAndRethrowWhenDeliveryOperationFails() {
        final IllegalStateException exception = new IllegalStateException("Boom");
        when(deliveryRejectService.processDeliveryReject(any())).thenThrow(exception);

        assertSame(exception, assertThrows(IllegalStateException.class, () -> adapter.reject(command())));

        final DeliveryRejectCommunicationEvent event = publishedEvent();
        assertEquals(REQUEST_XML, event.getRequest());
        assertNull(event.getResponse());
        assertEquals("Boom", event.getFaultDescription());
    }

    private DeliveryRejectCommunicationEvent publishedEvent() {
        final ArgumentCaptor<DeliveryRejectCommunicationEvent> captor =
                ArgumentCaptor.forClass(DeliveryRejectCommunicationEvent.class);
        verify(processHubEventPublisher).publish(captor.capture());
        return captor.getValue();
    }

    private static ShipmentRejectCommand command() {
        return new ShipmentRejectCommand(PROCESS_ID, null, List.of(new ShipmentRejectItem(new TrackingNumber("TRK-1"),
                new DepartmentCode("KT1"), new SupplierCode("SUP-01"), DeliveryStatus.REJECTED, new RejectReason("Damaged"))));
    }
}
