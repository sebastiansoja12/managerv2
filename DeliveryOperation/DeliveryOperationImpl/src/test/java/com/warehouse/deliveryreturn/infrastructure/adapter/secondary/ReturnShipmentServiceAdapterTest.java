package com.warehouse.deliveryreturn.infrastructure.adapter.secondary;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import com.warehouse.commonassets.identificator.ProcessId;
import com.warehouse.commonassets.identificator.ShipmentId;
import com.warehouse.deliveryreturn.domain.vo.ReturnShipmentIdentity;
import com.warehouse.process.ProcessHubEventPublisher;
import com.warehouse.process.infrastructure.event.ShipmentReturnCommunicationEvent;
import com.warehouse.shipment.infrastructure.ShipmentApiService;
import com.warehouse.shipment.infrastructure.dto.ShipmentReturnResponseDto;
import com.warehouse.xmlconverter.XmlToStringServiceImpl;

class ReturnShipmentServiceAdapterTest {

    private static final ShipmentId SHIPMENT_ID = new ShipmentId(1L);
    private static final ShipmentId RETURN_SHIPMENT_ID = new ShipmentId(77L);
    private static final ReturnShipmentIdentity IDENTITY = new ReturnShipmentIdentity(SHIPMENT_ID, RETURN_SHIPMENT_ID);

    private final ShipmentApiService shipmentApiService = mock(ShipmentApiService.class);
    private final ProcessHubEventPublisher processHubEventPublisher = mock(ProcessHubEventPublisher.class);
    private final ReturnShipmentServiceAdapter adapter = new ReturnShipmentServiceAdapter(shipmentApiService,
            processHubEventPublisher, new XmlToStringServiceImpl());

    @Test
    void shouldLogRequestAndResponseAsXml() {
        when(shipmentApiService.returnShipment(SHIPMENT_ID, RETURN_SHIPMENT_ID))
                .thenReturn(new ShipmentReturnResponseDto(SHIPMENT_ID, RETURN_SHIPMENT_ID, "RET-77"));

        adapter.returnShipment(new ProcessId(UUID.randomUUID()), IDENTITY);

        final ShipmentReturnCommunicationEvent event = publishedEvent();
        assertThat(event.getRequest()).contains("<ReturnShipmentRequest>",
                "<shipmentId>", "<value>1</value>", "<returnShipmentId>", "<value>77</value>");
        assertThat(event.getResponse()).contains("<ReturnShipmentResponse>",
                "<newShipmentId>", "<value>77</value>", "<newTrackingNumber>RET-77</newTrackingNumber>");
        assertThat(event.getFaultDescription()).isNull();
    }

    @Test
    void shouldLogRequestAsXmlWhenReturnFails() {
        when(shipmentApiService.returnShipment(SHIPMENT_ID, RETURN_SHIPMENT_ID))
                .thenThrow(new IllegalStateException("Cannot return shipment in current status"));

        adapter.returnShipment(new ProcessId(UUID.randomUUID()), IDENTITY);

        final ShipmentReturnCommunicationEvent event = publishedEvent();
        assertThat(event.getRequest()).contains("<ReturnShipmentRequest>", "<value>77</value>");
        assertThat(event.getResponse()).isNull();
        assertThat(event.getFaultDescription()).isEqualTo("Cannot return shipment in current status");
    }

    private ShipmentReturnCommunicationEvent publishedEvent() {
        final ArgumentCaptor<ShipmentReturnCommunicationEvent> event = ArgumentCaptor.forClass(ShipmentReturnCommunicationEvent.class);
        verify(processHubEventPublisher).publish(event.capture());
        return event.getValue();
    }
}
