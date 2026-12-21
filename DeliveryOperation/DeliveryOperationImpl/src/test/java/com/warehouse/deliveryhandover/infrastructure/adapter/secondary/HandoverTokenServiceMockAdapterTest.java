package com.warehouse.deliveryhandover.infrastructure.adapter.secondary;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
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
import com.warehouse.deliveryhandover.domain.enumeration.HandoverTokenCheck;
import com.warehouse.deliveryhandover.domain.vo.HandoverCode;
import com.warehouse.process.ProcessHubEventPublisher;
import com.warehouse.process.infrastructure.event.HandoverTokenVerificationCommunicationEvent;
import com.warehouse.process.infrastructure.event.ProcessLogEvent;
import com.warehouse.xmlconverter.ObjectConvertToStringService;

class HandoverTokenServiceMockAdapterTest {

    private static final ProcessId PROCESS_ID = new ProcessId(UUID.fromString("0b9a1f2e-6c4d-4a7e-8f11-3d2c1b0a9e87"));
    private static final ShipmentId SHIPMENT_ID = new ShipmentId(7L);
    private static final HandoverCode CODE = new HandoverCode("493817");

    private final ProcessHubEventPublisher processHubEventPublisher = mock(ProcessHubEventPublisher.class);

    private final HandoverTokenServiceMockAdapter adapter = new HandoverTokenServiceMockAdapter(
            processHubEventPublisher, new ObjectConvertToStringService());

    @Test
    void shouldConfirmWhenCodeIsProvided() {
        assertThat(adapter.redeem(PROCESS_ID, SHIPMENT_ID, CODE, false)).isEqualTo(HandoverTokenCheck.CONFIRMED);
    }

    @Test
    void shouldConfirmWhenCodeIsMissing() {
        assertThat(adapter.redeem(PROCESS_ID, SHIPMENT_ID, null, true)).isEqualTo(HandoverTokenCheck.CONFIRMED);
    }

    @Test
    void shouldPublishCommunicationWithoutCodeWhenCodeIsConfirmed() {
        adapter.redeem(PROCESS_ID, SHIPMENT_ID, CODE, false);

        final ArgumentCaptor<ProcessLogEvent> captor = ArgumentCaptor.forClass(ProcessLogEvent.class);
        verify(processHubEventPublisher).publish(captor.capture());
        final HandoverTokenVerificationCommunicationEvent event =
                (HandoverTokenVerificationCommunicationEvent) captor.getValue();
        assertThat(event.getProcessLogId()).isEqualTo(PROCESS_ID);
        assertThat(event.getServiceType()).isEqualTo(ServiceType.DELIVERY_OPERATION);
        assertThat(event.getTargetServiceType()).isEqualTo(ServiceType.DELIVERY_PROTECTION);
        assertThat(event.getProcessType()).isEqualTo(ProcessType.HANDOVER);
        assertThat(event.getRequest()).isEqualTo("HandoverTokenVerificationRequestLogDto[processId=" + PROCESS_ID
                + ", shipmentId=7, codeProvided=true, registeredOffline=false]");
        assertThat(event.getResponse())
                .isEqualTo("HandoverTokenVerificationResponseLogDto[result=CONFIRMED, registeredOffline=false]");
        assertThat(event.getFaultDescription()).isNull();
    }

    @Test
    void shouldConfirmWhenProcessLogCannotBePublished() {
        doThrow(new IllegalStateException("process not found")).when(processHubEventPublisher).publish(any());

        assertThat(adapter.redeem(PROCESS_ID, SHIPMENT_ID, CODE, false)).isEqualTo(HandoverTokenCheck.CONFIRMED);
    }
}
