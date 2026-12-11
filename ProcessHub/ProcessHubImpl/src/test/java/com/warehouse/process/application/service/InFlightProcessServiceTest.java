package com.warehouse.process.application.service;

import static com.warehouse.process.ProcessHubTestFixtures.CREATED_AT;
import static com.warehouse.process.ProcessHubTestFixtures.USER_ID;
import static com.warehouse.process.ProcessHubTestFixtures.processLog;
import static com.warehouse.process.ProcessHubTestFixtures.shipmentRejected;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.clearInvocations;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.reset;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.stream.IntStream;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import com.warehouse.commonassets.enumeration.ProcessStatus;
import com.warehouse.commonassets.identificator.OperatorId;
import com.warehouse.commonassets.identificator.ProcessId;
import com.warehouse.eventoutbox.application.port.secondary.DomainEventPublisher;
import com.warehouse.eventoutbox.domain.model.DomainEvent;
import com.warehouse.process.application.port.primary.InFlightProcessPort;
import com.warehouse.process.application.port.primary.InFlightProcessPortImpl;
import com.warehouse.process.application.port.secondary.OperatorContextPort;
import com.warehouse.process.application.port.secondary.ProcessRepository;
import com.warehouse.process.domain.event.ProcessEvent;
import com.warehouse.process.domain.event.ProcessFinished;
import com.warehouse.process.domain.event.ProcessInterrupted;
import com.warehouse.process.domain.event.ProcessShipmentRejected;
import com.warehouse.process.domain.model.ProcessLog;
import com.warehouse.process.domain.vo.CommunicationLogState;
import com.warehouse.process.domain.vo.ShipmentRejected;

class InFlightProcessServiceTest {

    private static final OperatorId OPERATOR_ID = OperatorId.of(10L);
    private static final OperatorId OTHER_OPERATOR_ID = OperatorId.of(20L);
    private static final Duration IDLE_TIMEOUT = Duration.ofMinutes(15);

    private final ProcessRepository processRepository = mock(ProcessRepository.class);
    private final DomainEventPublisher domainEventPublisher = mock(DomainEventPublisher.class);
    private final OperatorContextPort operatorContextPort = mock(OperatorContextPort.class);

    private final ProcessLog opened = processLog();
    private final ProcessId processId = opened.processId();
    private final ProcessLog stored = ProcessLog.rehydrate(opened.state());

    @BeforeEach
    void setUp() {
        when(operatorContextPort.getCurrentOperatorId()).thenReturn(OPERATOR_ID);
        doAnswer(invocation -> {
            invocation.<Runnable>getArgument(1).run();
            return null;
        }).when(operatorContextPort).runAs(any(), any());
        when(processRepository.findByIdForUpdate(processId)).thenReturn(Optional.of(stored));
    }

    @Test
    void shouldNotTouchDatabaseWhileProcessIsInFlight() {
        final InFlightProcessService service = openedService(CREATED_AT);

        register(service, "first");
        register(service, "second");

        verify(processRepository, never()).findByIdForUpdate(any());
        verify(processRepository, never()).save(any());
        verify(domainEventPublisher, never()).publish(any());
    }

    @Test
    void shouldStoreAllChangesWithSingleSaveAndEventWhenProcessFinishes() {
        final InFlightProcessService service = openedService(CREATED_AT);
        register(service, "first");
        register(service, "second");

        finish(service);

        verify(processRepository, times(1)).save(stored);
        assertThat(requests()).containsExactly("first", "second");
        assertThat(stored.snapshot().status()).isEqualTo(ProcessStatus.SUCCESS);
        assertThat(publishedEvent()).isInstanceOf(ProcessFinished.class);
    }

    @Test
    void shouldKeepCommunicationStoredMeanwhileByAnotherInstance() {
        final InFlightProcessService service = openedService(CREATED_AT);
        register(service, "local");
        stored.registerShipmentRejection(rejection("remote"), USER_ID, CREATED_AT);

        finish(service);

        assertThat(requests()).containsExactlyInAnyOrder("remote", "local");
    }

    @Test
    void shouldStoreChangeDirectlyWhenProcessAlreadyFinished() {
        final InFlightProcessService service = openedService(CREATED_AT);
        finish(service);
        reset(domainEventPublisher);

        register(service, "late");

        verify(processRepository, times(2)).save(stored);
        assertThat(requests()).containsExactly("late");
        assertThat(publishedEvent()).isInstanceOf(ProcessShipmentRejected.class);
    }

    @Test
    void shouldNotChangeInFlightProcessOfAnotherOperator() {
        final InFlightProcessService service = openedService(CREATED_AT);
        when(operatorContextPort.getCurrentOperatorId()).thenReturn(OTHER_OPERATOR_ID);
        when(processRepository.findByIdForUpdate(processId)).thenReturn(Optional.empty());

        register(service, "foreign");

        assertThat(opened.snapshot().communicationLogs()).isEmpty();
        verify(processRepository, never()).save(any());
    }

    @Test
    void shouldStoreFinishedProcessOnNextRunWhenStoringFailed() {
        final InFlightProcessService service = openedService(CREATED_AT.plus(IDLE_TIMEOUT));
        register(service, "first");
        doThrow(new IllegalStateException("database is down")).when(processRepository).findByIdForUpdate(processId);
        assertThatThrownBy(() -> finish(service)).isInstanceOf(IllegalStateException.class);
        reset(processRepository);
        when(processRepository.findByIdForUpdate(processId)).thenReturn(Optional.of(stored));

        port(service, CREATED_AT.plus(IDLE_TIMEOUT)).storeAbandoned();

        assertThat(requests()).containsExactly("first");
        assertThat(stored.snapshot().status()).isEqualTo(ProcessStatus.SUCCESS);
        assertThat(publishedEvent()).isInstanceOf(ProcessFinished.class);
    }

    @Test
    void shouldStoreAbandonedProcessInContextOfItsOperatorAndForgetIt() {
        final InFlightProcessService service = openedService(CREATED_AT.plus(IDLE_TIMEOUT));
        register(service, "first");

        port(service, CREATED_AT.plus(IDLE_TIMEOUT)).storeAbandoned();
        port(service, CREATED_AT.plus(IDLE_TIMEOUT)).storeAbandoned();

        verify(operatorContextPort, times(1)).runAs(any(), any());
        verify(operatorContextPort).runAs(eq(OPERATOR_ID), any());
        verify(processRepository, times(1)).save(stored);
        assertThat(requests()).containsExactly("first");
        assertThat(publishedEvent()).isInstanceOf(ProcessInterrupted.class);
    }

    @Test
    void shouldKeepRecentlyChangedProcessInFlight() {
        final InFlightProcessService service = openedService(CREATED_AT.plus(IDLE_TIMEOUT).minusSeconds(1));

        port(service, CREATED_AT.plus(IDLE_TIMEOUT).minusSeconds(1)).storeAbandoned();

        verify(processRepository, never()).save(any());
    }

    @Test
    void shouldStoreRemainingProcessesWhenOneOfThemFails() {
        final InFlightProcessService service = openedService(CREATED_AT);
        final ProcessLog broken = processLog();
        service.open(broken);
        reset(domainEventPublisher);
        when(processRepository.findByIdForUpdate(broken.processId())).thenThrow(new IllegalStateException("fault"));

        port(service, CREATED_AT).storeAll();

        verify(domainEventPublisher, times(1)).publish(any());
        assertThat(((ProcessEvent) publishedEvent()).getSnapshot().processId()).isEqualTo(processId);
    }

    @Test
    void shouldHoldChangeUntilRunningFinishIsStoredAndThenStoreItDirectly() throws Exception {
        final InFlightProcessService service = openedService(CREATED_AT);
        final CountDownLatch storing = new CountDownLatch(1);
        final CountDownLatch release = new CountDownLatch(1);
        when(processRepository.findByIdForUpdate(processId)).thenAnswer(invocation -> {
            storing.countDown();
            release.await();
            return Optional.of(stored);
        });
        final ExecutorService executor = Executors.newFixedThreadPool(2);

        try {
            final Future<?> finish = executor.submit(() -> finish(service));
            assertThat(storing.await(10, TimeUnit.SECONDS)).isTrue();
            final Future<?> change = executor.submit(() -> register(service, "late"));
            assertThatThrownBy(() -> change.get(200, TimeUnit.MILLISECONDS)).isInstanceOf(TimeoutException.class);
            verify(processRepository, times(1)).findByIdForUpdate(processId);
            release.countDown();
            finish.get(10, TimeUnit.SECONDS);
            change.get(10, TimeUnit.SECONDS);
        } finally {
            release.countDown();
            executor.shutdownNow();
        }

        verify(processRepository, times(2)).findByIdForUpdate(processId);
        assertThat(opened.snapshot().communicationLogs()).isEmpty();
        assertThat(requests()).containsExactly("late");
    }

    @Test
    void shouldNotLoseChangesRegisteredConcurrentlyWithFinish() throws Exception {
        final InFlightProcessService service = openedService(CREATED_AT);
        final ExecutorService executor = Executors.newFixedThreadPool(8);
        when(processRepository.findByIdForUpdate(processId)).thenAnswer(invocation -> {
            synchronized (stored) {
                return Optional.of(ProcessLog.rehydrate(stored.state()));
            }
        });
        final List<String> saved = new ArrayList<>();

        try {
            final List<Future<?>> tasks = new ArrayList<>(IntStream.range(0, 500)
                    .<Future<?>>mapToObj(index -> executor.submit(() ->
                            service.change(processId, log -> log.registerShipmentRejection(
                                    rejection("request-" + index), USER_ID, CREATED_AT), log -> {
                                synchronized (saved) {
                                    saved.addAll(requests(log));
                                }
                                return new ProcessInterrupted(log.snapshot(), CREATED_AT);
                            })))
                    .toList());
            tasks.add(executor.submit(() -> service.finish(processId,
                    log -> log.finish(ProcessStatus.SUCCESS, null, CREATED_AT), log -> {
                        synchronized (saved) {
                            saved.addAll(requests(log));
                        }
                        return new ProcessFinished(log.snapshot(), CREATED_AT);
                    })));
            for (final Future<?> task : tasks) {
                task.get(30, TimeUnit.SECONDS);
            }
        } finally {
            executor.shutdownNow();
        }

        assertThat(saved).hasSize(500).doesNotHaveDuplicates();
    }

    private InFlightProcessService openedService(final Instant now) {
        final InFlightProcessService service = new InFlightProcessService(
                new ProcessLogStoreService(processRepository, domainEventPublisher), operatorContextPort,
                Clock.fixed(now, ZoneOffset.UTC));
        service.open(opened);
        reset(domainEventPublisher);
        clearInvocations(processRepository);
        return service;
    }

    private InFlightProcessPort port(final InFlightProcessService service, final Instant now) {
        return new InFlightProcessPortImpl(service, Clock.fixed(now, ZoneOffset.UTC), IDLE_TIMEOUT);
    }

    private void register(final InFlightProcessService service, final String request) {
        service.change(processId, log -> log.registerShipmentRejection(rejection(request), USER_ID, CREATED_AT),
                log -> new ProcessShipmentRejected(log.snapshot(), rejection(request), CREATED_AT));
    }

    private void finish(final InFlightProcessService service) {
        service.finish(processId, log -> log.finish(ProcessStatus.SUCCESS, null, CREATED_AT),
                log -> new ProcessFinished(log.snapshot(), CREATED_AT));
    }

    private ShipmentRejected rejection(final String request) {
        return shipmentRejected(request, "response", null);
    }

    private List<String> requests() {
        return requests(stored);
    }

    private List<String> requests(final ProcessLog processLog) {
        return processLog.snapshot().communicationLogs().stream().map(CommunicationLogState::request).toList();
    }

    private DomainEvent publishedEvent() {
        final ArgumentCaptor<DomainEvent> event = ArgumentCaptor.forClass(DomainEvent.class);
        verify(domainEventPublisher).publish(event.capture());
        return event.getValue();
    }
}
