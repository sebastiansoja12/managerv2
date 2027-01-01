package com.warehouse.deliverymissed.infrastructure.adapter.secondary;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import com.warehouse.commonassets.enumeration.ProcessType;
import com.warehouse.commonassets.enumeration.ServiceType;
import com.warehouse.commonassets.identificator.ProcessId;
import com.warehouse.commonassets.identificator.ShipmentId;
import com.warehouse.process.ProcessHubEventPublisher;
import com.warehouse.process.infrastructure.event.DeliveryAttemptNotificationCommunicationEvent;
import com.warehouse.shipment.infrastructure.ShipmentApiService;
import com.warehouse.xmlconverter.ObjectConvertToStringService;

class ShipmentNotificationServiceAdapterTest {

    private static final ProcessId PROCESS_ID = new ProcessId(UUID.randomUUID());

    private static final ShipmentId SHIPMENT_ID = new ShipmentId(1L);

    private final ShipmentApiService shipmentApiService = mock(ShipmentApiService.class);

    private final ProcessHubEventPublisher processHubEventPublisher = mock(ProcessHubEventPublisher.class);

    private final ShipmentNotificationServiceAdapter adapter = new ShipmentNotificationServiceAdapter(
            shipmentApiService, processHubEventPublisher, new ObjectConvertToStringService());

    @Test
    void shouldNotifyShipmentAndPublishCommunication() {
        adapter.notifyDeliveryAttemptFailed(PROCESS_ID, SHIPMENT_ID);

        verify(shipmentApiService).notifyDeliveryAttemptFailed(SHIPMENT_ID);
        final DeliveryAttemptNotificationCommunicationEvent event = publishedEvent();
        assertThat(event.getProcessLogId()).isEqualTo(PROCESS_ID);
        assertThat(event.getServiceType()).isEqualTo(ServiceType.DELIVERY_OPERATION);
        assertThat(event.getTargetServiceType()).isEqualTo(ServiceType.SHIPMENT_MANAGEMENT);
        assertThat(event.getProcessType()).isEqualTo(ProcessType.MISS);
        assertThat(event.getRequest()).isNotBlank();
        assertThat(event.getFaultDescription()).isNull();
    }

    @Test
    void shouldKeepSavedAttemptWhenShipmentCannotBeNotified() {
        doThrow(new IllegalStateException("Shipment not found"))
                .when(shipmentApiService).notifyDeliveryAttemptFailed(SHIPMENT_ID);

        adapter.notifyDeliveryAttemptFailed(PROCESS_ID, SHIPMENT_ID);

        assertThat(publishedEvent().getFaultDescription()).isEqualTo("Shipment not found");
    }

    private DeliveryAttemptNotificationCommunicationEvent publishedEvent() {
        final ArgumentCaptor<DeliveryAttemptNotificationCommunicationEvent> event =
                ArgumentCaptor.forClass(DeliveryAttemptNotificationCommunicationEvent.class);
        verify(processHubEventPublisher).publish(event.capture());
        return event.getValue();
    }
}
