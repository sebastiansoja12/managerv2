package com.warehouse.deliveryreturn.infrastructure.adapter.primary.kafka;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import com.warehouse.commonassets.context.OperatorContext;
import com.warehouse.commonassets.enumeration.ProcessType;
import com.warehouse.commonassets.enumeration.ServiceType;
import com.warehouse.commonassets.identificator.OperatorId;
import com.warehouse.process.ProcessHubEventPublisher;
import com.warehouse.process.infrastructure.event.ReturnTokenRedemptionCommunicationEvent;
import com.warehouse.process.infrastructure.event.ProcessLogEvent;
import com.warehouse.returning.api.event.ReturnTokenRedemptionRecordedIntegrationEvent;
import com.warehouse.returning.api.identificator.ProcessId;
import com.warehouse.returning.api.identificator.ShipmentId;

class ReturnTokenRedemptionListenerTest {

    private static final UUID PROCESS_ID = UUID.fromString("6f1c2b8e-3d4a-4f5b-9c6d-7e8f9a0b1c2d");
    private static final Instant OCCURRED_AT = Instant.parse("2026-12-10T10:15:30Z");

    private final ProcessHubEventPublisher publisher = mock(ProcessHubEventPublisher.class);
    private final OperatorContext operatorContext = mock(OperatorContext.class);
    private final ReturnTokenRedemptionListener listener = new ReturnTokenRedemptionListener(publisher, operatorContext);

    @Test
    void shouldPublishCommunicationAsEventOperator() {
        doAnswer(invocation -> {
            invocation.<Runnable>getArgument(1).run();
            return null;
        }).when(operatorContext).runAs(eq(new OperatorId(5L)), any(Runnable.class));

        listener.handle(new ReturnTokenRedemptionRecordedIntegrationEvent(UUID.randomUUID(), new ProcessId(PROCESS_ID),
                new ShipmentId(456L), new com.warehouse.returning.api.identificator.OperatorId(5L),
                "ReturnTokenRedeemRequest{shipmentId=456}", null, "Return token rejected by delivery protection",
                OCCURRED_AT));

        final ArgumentCaptor<ProcessLogEvent> captor = ArgumentCaptor.forClass(ProcessLogEvent.class);
        verify(publisher).publish(captor.capture());
        final ReturnTokenRedemptionCommunicationEvent event = (ReturnTokenRedemptionCommunicationEvent) captor.getValue();
        assertThat(event.getProcessLogId().value()).isEqualTo(PROCESS_ID);
        assertThat(event.getServiceType()).isEqualTo(ServiceType.RETURNING_TRACK_MANAGER);
        assertThat(event.getTargetServiceType()).isEqualTo(ServiceType.DELIVERY_PROTECTION);
        assertThat(event.getProcessType()).isEqualTo(ProcessType.RETURN);
        assertThat(event.getRequest()).isEqualTo("ReturnTokenRedeemRequest{shipmentId=456}");
        assertThat(event.getResponse()).isNull();
        assertThat(event.getFaultDescription()).isEqualTo("Return token rejected by delivery protection");
        assertThat(event.getCreatedAt()).isEqualTo(LocalDateTime.ofInstant(OCCURRED_AT, ZoneId.systemDefault()));
    }
}
