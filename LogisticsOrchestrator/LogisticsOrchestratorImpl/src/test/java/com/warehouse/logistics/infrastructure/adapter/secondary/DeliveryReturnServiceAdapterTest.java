package com.warehouse.logistics.infrastructure.adapter.secondary;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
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
import com.warehouse.delivery.dto.DeliveryStatusDto;
import com.warehouse.deliveryreturn.infrastructure.api.DeliveryReturnService;
import com.warehouse.deliveryreturn.infrastructure.api.dto.DeliveryReturnResponseDetailsDto;
import com.warehouse.deliveryreturn.infrastructure.api.dto.DeliveryReturnResponseDto;
import com.warehouse.deliveryreturn.infrastructure.api.dto.ReturnTokenDto;
import com.warehouse.deliveryreturn.infrastructure.api.dto.UpdateStatusDto;
import com.warehouse.logistics.application.port.primary.command.ShipmentReturnCommand;
import com.warehouse.logistics.application.port.primary.command.ShipmentReturnItem;
import com.warehouse.logistics.application.port.primary.result.ShipmentReturnResult;
import com.warehouse.logistics.domain.vo.ReturnToken;
import com.warehouse.logistics.infrastructure.adapter.secondary.mapper.DeliveryReturnDtoMapper;
import com.warehouse.logistics.infrastructure.adapter.secondary.mapper.DeviceInformationDtoMapper;
import com.warehouse.process.ProcessHubEventPublisher;
import com.warehouse.process.infrastructure.event.DeliveryReturnCommunicationEvent;
import com.warehouse.xmlconverter.XmlToStringServiceImpl;

class DeliveryReturnServiceAdapterTest {

    private static final ProcessId PROCESS_ID = new ProcessId(UUID.fromString("7c2d9e3f-4a5b-4c6d-8e7f-9a0b1c2d3e4f"));
    private static final String TOKEN = "482913";
    private static final String REQUEST_XML = """
            <?xml version="1.0" encoding="UTF-8" standalone="yes"?>
            <DeliveryReturnRequest>
                <DeliveryReturnDetails>
                    <DeliveryReturnDetail>
                        <TrackingNumber>TRK-1</TrackingNumber>
                        <DeliveryStatus>RETURN</DeliveryStatus>
                        <DepartmentCode>KT1</DepartmentCode>
                        <SupplierCode>SUP-01</SupplierCode>
                    </DeliveryReturnDetail>
                </DeliveryReturnDetails>
            </DeliveryReturnRequest>
            """;

    private final DeliveryReturnService deliveryReturnService = mock(DeliveryReturnService.class);
    private final ProcessHubEventPublisher processHubEventPublisher = mock(ProcessHubEventPublisher.class);
    private final DeliveryReturnServiceAdapter adapter = new DeliveryReturnServiceAdapter(deliveryReturnService,
            new DeliveryReturnDtoMapper(mock(DeviceInformationDtoMapper.class)), processHubEventPublisher,
            new XmlToStringServiceImpl());

    @Test
    void shouldPublishXmlCommunicationWithoutReturnToken() {
        when(deliveryReturnService.processDeliveryReturn(any())).thenReturn(new DeliveryReturnResponseDto(List.of(
                details("TRK-1", UpdateStatusDto.OK, null, new TrackingNumber("TRK-9")),
                details("TRK-2", UpdateStatusDto.NOT_OK, "Wrong return token", null)), null));

        final ShipmentReturnResult result = adapter.returnShipments(command());

        assertEquals(2, result.details().size());
        final DeliveryReturnCommunicationEvent event = publishedEvent();
        assertEquals(PROCESS_ID, event.getProcessLogId());
        assertEquals(ServiceType.LOGISTICS_ORCHESTRATOR, event.getServiceType());
        assertEquals(ServiceType.DELIVERY_OPERATION, event.getTargetServiceType());
        assertEquals(ProcessType.RETURN, event.getProcessType());
        assertEquals(REQUEST_XML, event.getRequest());
        assertEquals("""
                <?xml version="1.0" encoding="UTF-8" standalone="yes"?>
                <DeliveryReturnResponse>
                    <DeliveryReturnResponseDetails>
                        <DeliveryReturnResponseDetail>
                            <TrackingNumber>TRK-1</TrackingNumber>
                            <NewTrackingNumber>TRK-9</NewTrackingNumber>
                            <UpdateStatus>OK</UpdateStatus>
                        </DeliveryReturnResponseDetail>
                        <DeliveryReturnResponseDetail>
                            <TrackingNumber>TRK-2</TrackingNumber>
                            <UpdateStatus>NOT_OK</UpdateStatus>
                            <ErrorMessage>Wrong return token</ErrorMessage>
                        </DeliveryReturnResponseDetail>
                    </DeliveryReturnResponseDetails>
                </DeliveryReturnResponse>
                """, event.getResponse());
        assertEquals("Wrong return token", event.getFaultDescription());
        assertFalse((event.getRequest() + event.getResponse()).contains(TOKEN));
    }

    @Test
    void shouldPublishFaultAndRethrowWhenDeliveryOperationFails() {
        final IllegalStateException exception = new IllegalStateException("Boom");
        when(deliveryReturnService.processDeliveryReturn(any())).thenThrow(exception);

        assertSame(exception, assertThrows(IllegalStateException.class, () -> adapter.returnShipments(command())));

        final DeliveryReturnCommunicationEvent event = publishedEvent();
        assertEquals(REQUEST_XML, event.getRequest());
        assertNull(event.getResponse());
        assertEquals("Boom", event.getFaultDescription());
    }

    private DeliveryReturnCommunicationEvent publishedEvent() {
        final ArgumentCaptor<DeliveryReturnCommunicationEvent> captor =
                ArgumentCaptor.forClass(DeliveryReturnCommunicationEvent.class);
        verify(processHubEventPublisher).publish(captor.capture());
        return captor.getValue();
    }

    private static ShipmentReturnCommand command() {
        return new ShipmentReturnCommand(PROCESS_ID, null, List.of(new ShipmentReturnItem(new TrackingNumber("TRK-1"),
                new DepartmentCode("KT1"), new SupplierCode("SUP-01"), DeliveryStatus.RETURN, new ReturnToken(TOKEN))));
    }

    private static DeliveryReturnResponseDetailsDto details(final String trackingNumber,
                                                            final UpdateStatusDto updateStatus,
                                                            final String errorMessage,
                                                            final TrackingNumber newTrackingNumber) {
        return new DeliveryReturnResponseDetailsDto(null, null, null, null, DeliveryStatusDto.RETURN,
                new ReturnTokenDto(TOKEN), updateStatus, errorMessage, new TrackingNumber(trackingNumber), null,
                newTrackingNumber);
    }
}
