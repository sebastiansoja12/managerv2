package com.warehouse.deliveryhandover.infrastructure.adapter.secondary;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import com.warehouse.commonassets.enumeration.ProcessType;
import com.warehouse.commonassets.enumeration.ServiceType;
import com.warehouse.commonassets.identificator.ProcessId;
import com.warehouse.commonassets.identificator.TrackingNumber;
import com.warehouse.deliveryhandover.domain.enumeration.HandoverFailureReason;
import com.warehouse.deliveryhandover.domain.enumeration.HandoverType;
import com.warehouse.deliveryhandover.domain.vo.HandoverCode;
import com.warehouse.deliveryhandover.domain.vo.HandoverShipment;
import com.warehouse.process.ProcessHubEventPublisher;
import com.warehouse.process.infrastructure.event.ShipmentHandoverRejectionCommunicationEvent;
import com.warehouse.xmlconverter.ObjectConvertToStringService;

class ProcessHubServiceAdapterTest {

    private final ProcessHubEventPublisher processHubEventPublisher = mock(ProcessHubEventPublisher.class);
    private final ProcessHubServiceAdapter processHubServiceAdapter = new ProcessHubServiceAdapter(
            processHubEventPublisher, new ObjectConvertToStringService());

    @Test
    void shouldPublishRejectedShipmentWithFailureReason() {
        final ProcessId processId = new ProcessId(UUID.randomUUID());
        final HandoverShipment shipment = new HandoverShipment(new TrackingNumber("TRK-001"), new HandoverCode("123456"),
                HandoverType.MANUAL);

        processHubServiceAdapter.registerHandoverRejection(processId, shipment, HandoverFailureReason.SCAN_REQUIRED);

        final ArgumentCaptor<ShipmentHandoverRejectionCommunicationEvent> event =
                ArgumentCaptor.forClass(ShipmentHandoverRejectionCommunicationEvent.class);
        verify(processHubEventPublisher).publish(event.capture());
        assertThat(event.getValue().getProcessLogId()).isEqualTo(processId);
        assertThat(event.getValue().getServiceType()).isEqualTo(ServiceType.DELIVERY_OPERATION);
        assertThat(event.getValue().getTargetServiceType()).isEqualTo(ServiceType.DELIVERY_OPERATION);
        assertThat(event.getValue().getProcessType()).isEqualTo(ProcessType.HANDOVER);
        assertThat(event.getValue().getRequest()).isEqualTo(shipment.toString()).doesNotContain("123456");
        assertThat(event.getValue().getResponse()).isNull();
        assertThat(event.getValue().getFaultDescription()).isEqualTo("Shipment must be scanned at delivery");
    }
}
