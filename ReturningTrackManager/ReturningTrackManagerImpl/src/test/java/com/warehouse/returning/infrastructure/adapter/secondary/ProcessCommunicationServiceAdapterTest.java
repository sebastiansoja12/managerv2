package com.warehouse.returning.infrastructure.adapter.secondary;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowable;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

import com.warehouse.eventoutbox.application.port.secondary.IntegrationEventPublisher;
import com.warehouse.eventoutbox.integration.model.IntegrationEvent;
import com.warehouse.returning.api.event.ReturnTokenRedemptionRecordedIntegrationEvent;
import com.warehouse.returning.domain.vo.OperatorId;
import com.warehouse.returning.domain.vo.ProcessId;
import com.warehouse.returning.domain.vo.ReturnToken;
import com.warehouse.returning.domain.vo.ReturnTokenValidation;
import com.warehouse.returning.domain.vo.ShipmentId;
import com.warehouse.returning.infrastructure.adapter.secondary.security.CurrentUserService;

class ProcessCommunicationServiceAdapterTest {

    private static final ProcessId PROCESS_ID = new ProcessId(UUID.fromString("6f1c2b8e-3d4a-4f5b-9c6d-7e8f9a0b1c2d"));
    private static final ShipmentId SHIPMENT_ID = new ShipmentId(456L);
    private static final ReturnToken RETURN_TOKEN = new ReturnToken("123456");
    private static final Instant NOW = Instant.parse("2026-12-10T10:15:30Z");

    private final IntegrationEventPublisher publisher = mock(IntegrationEventPublisher.class);
    private final CurrentUserService currentUserService = mock(CurrentUserService.class);
    private final ProcessCommunicationServiceAdapter adapter = new ProcessCommunicationServiceAdapter(publisher,
            new TransactionTemplate(mock(PlatformTransactionManager.class)), currentUserService,
            Clock.fixed(NOW, ZoneOffset.UTC));

    @Test
    void shouldPublishRedemptionRecordedEvent() {
        when(currentUserService.currentOperatorId()).thenReturn(new OperatorId(5L));

        adapter.recordRedemption(PROCESS_ID, SHIPMENT_ID, RETURN_TOKEN, ReturnTokenValidation.valid(SHIPMENT_ID));

        final ArgumentCaptor<IntegrationEvent> captor = ArgumentCaptor.forClass(IntegrationEvent.class);
        verify(publisher).publish(captor.capture());
        final ReturnTokenRedemptionRecordedIntegrationEvent event =
                (ReturnTokenRedemptionRecordedIntegrationEvent) captor.getValue();
        assertThat(event.processId().value()).isEqualTo(PROCESS_ID.value());
        assertThat(event.operatorId().value()).isEqualTo(5L);
        assertThat(event.shipmentId().value()).isEqualTo(456L);
        assertThat(event.request()).contains("shipmentId=456");
        assertThat(event.response()).contains("valid=true");
        assertThat(event.faultDescription()).isNull();
        assertThat(event.occurredAt()).isEqualTo(NOW);
        assertThat(event.eventKey()).isEqualTo(PROCESS_ID.value().toString());
    }

    @Test
    void shouldPublishFaultWithoutResponseWhenRedemptionFailed() {
        when(currentUserService.currentOperatorId()).thenReturn(new OperatorId(5L));

        adapter.recordRedemption(PROCESS_ID, SHIPMENT_ID, RETURN_TOKEN,
                ReturnTokenValidation.invalid(SHIPMENT_ID, "Return token rejected by delivery protection"));

        final ArgumentCaptor<IntegrationEvent> captor = ArgumentCaptor.forClass(IntegrationEvent.class);
        verify(publisher).publish(captor.capture());
        final ReturnTokenRedemptionRecordedIntegrationEvent event =
                (ReturnTokenRedemptionRecordedIntegrationEvent) captor.getValue();
        assertThat(event.response()).isNull();
        assertThat(event.faultDescription()).isEqualTo("Return token rejected by delivery protection");
    }

    @Test
    void shouldNotRecordWhenProcessIdMissing() {
        adapter.recordRedemption(null, SHIPMENT_ID, RETURN_TOKEN, ReturnTokenValidation.valid(SHIPMENT_ID));

        verifyNoInteractions(publisher);
    }

    @Test
    void shouldNotFailValidationWhenRecordingFails() {
        when(currentUserService.currentOperatorId()).thenReturn(new OperatorId(5L));
        doThrow(new IllegalStateException("outbox down")).when(publisher).publish(any());

        assertThat(catchThrowable(() -> adapter.recordRedemption(PROCESS_ID, SHIPMENT_ID, RETURN_TOKEN,
                ReturnTokenValidation.valid(SHIPMENT_ID)))).isNull();
    }

    @Test
    void shouldNotFailValidationWhenOperatorMissing() {
        when(currentUserService.currentOperatorId()).thenThrow(new IllegalArgumentException("Operator ID is required"));

        assertThat(catchThrowable(() -> adapter.recordRedemption(PROCESS_ID, SHIPMENT_ID, RETURN_TOKEN,
                ReturnTokenValidation.valid(SHIPMENT_ID)))).isNull();
        verifyNoInteractions(publisher);
    }
}
