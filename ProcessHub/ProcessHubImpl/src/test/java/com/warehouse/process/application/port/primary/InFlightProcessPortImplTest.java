package com.warehouse.process.application.port.primary;

import static com.warehouse.process.ProcessHubTestFixtures.CREATED_AT;
import static com.warehouse.process.ProcessHubTestFixtures.USER_ID;
import static com.warehouse.process.ProcessHubTestFixtures.processLog;
import static com.warehouse.process.ProcessHubTestFixtures.shipmentRejected;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.isA;
import static org.mockito.Mockito.clearInvocations;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.warehouse.commonassets.identificator.OperatorId;
import com.warehouse.eventoutbox.application.port.secondary.DomainEventPublisher;
import com.warehouse.process.application.port.secondary.OperatorContextPort;
import com.warehouse.process.application.port.secondary.ProcessRepository;
import com.warehouse.process.application.service.InFlightProcessService;
import com.warehouse.process.application.service.ProcessLogStoreService;
import com.warehouse.process.domain.event.ProcessInterrupted;
import com.warehouse.process.domain.event.ProcessShipmentRejected;
import com.warehouse.process.domain.model.ProcessLog;
import com.warehouse.process.domain.vo.CommunicationLogState;
import com.warehouse.process.domain.vo.ShipmentRejected;

class InFlightProcessPortImplTest {

    private static final Duration IDLE_TIMEOUT = Duration.ofMinutes(15);
    private static final ShipmentRejected REJECTION = shipmentRejected("request", "response", null);

    private final ProcessRepository processRepository = mock(ProcessRepository.class);
    private final DomainEventPublisher domainEventPublisher = mock(DomainEventPublisher.class);
    private final OperatorContextPort operatorContextPort = mock(OperatorContextPort.class);

    private final ProcessLog opened = processLog();
    private final ProcessLog stored = ProcessLog.rehydrate(opened.state());

    @BeforeEach
    void setUp() {
        when(operatorContextPort.getCurrentOperatorId()).thenReturn(OperatorId.of(10L));
        doAnswer(invocation -> {
            invocation.<Runnable>getArgument(1).run();
            return null;
        }).when(operatorContextPort).runAs(any(), any());
        when(processRepository.findByIdForUpdate(opened.processId())).thenReturn(Optional.of(stored));
    }

    @Test
    void shouldStoreProcessUnchangedForIdleTimeout() {
        final InFlightProcessPort port = portWithInFlightProcess(CREATED_AT.plus(IDLE_TIMEOUT));

        port.storeAbandoned();

        assertProcessStored();
    }

    @Test
    void shouldKeepProcessChangedWithinIdleTimeoutInFlight() {
        final InFlightProcessPort port = portWithInFlightProcess(CREATED_AT.plus(IDLE_TIMEOUT).minusMillis(1));

        port.storeAbandoned();

        verify(processRepository, never()).save(any());
        verify(domainEventPublisher, never()).publish(any());
        assertThat(stored.snapshot().communicationLogs()).isEmpty();
    }

    @Test
    void shouldStoreAllProcessesRegardlessOfIdleTimeout() {
        final InFlightProcessPort port = portWithInFlightProcess(CREATED_AT);

        port.storeAll();

        assertProcessStored();
    }

    private InFlightProcessPort portWithInFlightProcess(final Instant now) {
        final Clock clock = Clock.fixed(now, ZoneOffset.UTC);
        final InFlightProcessService service = new InFlightProcessService(
                new ProcessLogStoreService(processRepository, domainEventPublisher), operatorContextPort, clock);
        service.open(opened);
        service.change(opened.processId(),
                processLog -> processLog.registerShipmentRejection(REJECTION, USER_ID, CREATED_AT),
                processLog -> new ProcessShipmentRejected(processLog.snapshot(), REJECTION, CREATED_AT));
        clearInvocations(processRepository, domainEventPublisher);
        return new InFlightProcessPortImpl(service, clock, IDLE_TIMEOUT);
    }

    private void assertProcessStored() {
        verify(processRepository).save(stored);
        verify(domainEventPublisher).publish(isA(ProcessInterrupted.class));
        assertThat(stored.snapshot().communicationLogs())
                .extracting(CommunicationLogState::request)
                .containsExactly("request");
    }
}
