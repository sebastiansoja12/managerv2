package com.warehouse.deliverymissed.infrastructure.adapter.secondary;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import com.warehouse.commonassets.enumeration.ProcessType;
import com.warehouse.commonassets.enumeration.ServiceType;
import com.warehouse.commonassets.identificator.ProcessId;
import com.warehouse.commonassets.identificator.ShipmentId;
import com.warehouse.commonassets.identificator.TrackingNumber;
import com.warehouse.process.ProcessHubEventPublisher;
import com.warehouse.process.infrastructure.event.ShipmentIdentificationCommunicationEvent;
import com.warehouse.shipment.infrastructure.ShipmentApiService;
import com.warehouse.shipment.infrastructure.dto.ShipmentTrackingDto;
import com.warehouse.xmlconverter.ObjectConvertToStringService;

class ShipmentIdentificationServiceAdapterTest {

    private static final ProcessId PROCESS_ID = new ProcessId(UUID.randomUUID());
    private static final TrackingNumber TRACKING_NUMBER = new TrackingNumber("TRK-1");
    private static final ShipmentId SHIPMENT_ID = new ShipmentId(1L);

    private final ShipmentApiService shipmentApiService = mock(ShipmentApiService.class);
    private final ProcessHubEventPublisher processHubEventPublisher = mock(ProcessHubEventPublisher.class);
    private final ShipmentIdentificationServiceAdapter shipmentIdentificationServiceAdapter =
            new ShipmentIdentificationServiceAdapter(shipmentApiService, processHubEventPublisher,
                    new ObjectConvertToStringService());

    @Test
    void shouldIdentifyShipmentAndPublishCommunication() {
        when(shipmentApiService.getShipmentTracking(TRACKING_NUMBER)).thenReturn(new ShipmentTrackingDto(SHIPMENT_ID,
                TRACKING_NUMBER.value(), null, null, null, null, null, List.of()));

        assertEquals(Optional.of(SHIPMENT_ID),
                shipmentIdentificationServiceAdapter.findShipmentId(PROCESS_ID, TRACKING_NUMBER));

        final ShipmentIdentificationCommunicationEvent event = publishedEvent();
        assertEquals(PROCESS_ID, event.getProcessLogId());
        assertEquals(ServiceType.DELIVERY_OPERATION, event.getServiceType());
        assertEquals(ServiceType.SHIPMENT_MANAGEMENT, event.getTargetServiceType());
        assertEquals(ProcessType.MISS, event.getProcessType());
        assertNotNull(event.getRequest());
        assertNotNull(event.getResponse());
        assertNull(event.getFaultDescription());
    }

    @Test
    void shouldPublishFaultWhenShipmentCannotBeIdentified() {
        when(shipmentApiService.getShipmentTracking(TRACKING_NUMBER))
                .thenThrow(new IllegalStateException("Shipment not found"));

        assertEquals(Optional.empty(), shipmentIdentificationServiceAdapter.findShipmentId(PROCESS_ID, TRACKING_NUMBER));

        final ShipmentIdentificationCommunicationEvent event = publishedEvent();
        assertNull(event.getResponse());
        assertEquals("Shipment not found", event.getFaultDescription());
    }

    @Test
    void shouldNotCallShipmentManagementForBlankTrackingNumber() {
        assertEquals(Optional.empty(),
                shipmentIdentificationServiceAdapter.findShipmentId(PROCESS_ID, new TrackingNumber(" ")));

        verifyNoInteractions(shipmentApiService, processHubEventPublisher);
    }

    private ShipmentIdentificationCommunicationEvent publishedEvent() {
        final ArgumentCaptor<ShipmentIdentificationCommunicationEvent> captor =
                ArgumentCaptor.forClass(ShipmentIdentificationCommunicationEvent.class);
        verify(processHubEventPublisher).publish(captor.capture());
        return captor.getValue();
    }
}
