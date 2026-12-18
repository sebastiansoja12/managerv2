package com.warehouse.deliverycollect.infrastructure.adapter.secondary;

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
import com.warehouse.deliverycollect.domain.enumeration.CollectFailureReason;
import com.warehouse.deliverycollect.domain.enumeration.CollectType;
import com.warehouse.deliverycollect.domain.vo.CollectDetail;
import com.warehouse.process.ProcessHubEventPublisher;
import com.warehouse.process.infrastructure.event.ShipmentCollectCommunicationEvent;
import com.warehouse.xmlconverter.ObjectConvertToStringService;

class ProcessHubServiceAdapterTest {

    private final ProcessHubEventPublisher processHubEventPublisher = mock(ProcessHubEventPublisher.class);
    private final ProcessHubServiceAdapter processHubServiceAdapter = new ProcessHubServiceAdapter(
            processHubEventPublisher, new ObjectConvertToStringService());

    @Test
    void shouldPublishRejectedShipmentWithFailureReason() {
        final ProcessId processId = new ProcessId(UUID.randomUUID());
        final CollectDetail collectDetail = new CollectDetail(new TrackingNumber("TRK-001"), CollectType.MANUAL);

        processHubServiceAdapter.registerCollectRejection(processId, collectDetail, CollectFailureReason.SCAN_REQUIRED);

        final ArgumentCaptor<ShipmentCollectCommunicationEvent> event =
                ArgumentCaptor.forClass(ShipmentCollectCommunicationEvent.class);
        verify(processHubEventPublisher).publish(event.capture());
        assertThat(event.getValue().getProcessLogId()).isEqualTo(processId);
        assertThat(event.getValue().getServiceType()).isEqualTo(ServiceType.DELIVERY_OPERATION);
        assertThat(event.getValue().getTargetServiceType()).isEqualTo(ServiceType.DELIVERY_OPERATION);
        assertThat(event.getValue().getProcessType()).isEqualTo(ProcessType.COLLECT);
        assertThat(event.getValue().getRequest()).isEqualTo(collectDetail.toString());
        assertThat(event.getValue().getResponse()).isNull();
        assertThat(event.getValue().getFaultDescription()).isEqualTo("Shipment must be scanned at pickup");
    }
}
