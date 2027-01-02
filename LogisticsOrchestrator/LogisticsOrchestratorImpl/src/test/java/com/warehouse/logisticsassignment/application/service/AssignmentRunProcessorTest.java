package com.warehouse.logisticsassignment.application.service;

import com.warehouse.logisticsassignment.application.port.secondary.AssignmentCandidate;
import com.warehouse.commonassets.identificator.ShipmentId;
import com.warehouse.logisticsassignment.application.port.secondary.AssignmentRunMetrics;
import com.warehouse.logisticsassignment.application.port.secondary.AwaitingCourierQuery;
import com.warehouse.logisticsassignment.application.port.secondary.AwaitingDeliveryServicePort;
import com.warehouse.logisticsassignment.application.port.secondary.DepartmentAssignmentRunRepository;
import com.warehouse.logisticsassignment.application.port.secondary.ShipmentServicePort;
import com.warehouse.logisticsassignment.domain.enumeration.DepartmentAssignmentRunStatus;
import com.warehouse.logisticsassignment.domain.model.CourierRoster;
import com.warehouse.logisticsassignment.domain.model.DepartmentAssignmentRun;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.transaction.support.TransactionOperations;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static com.warehouse.logisticsassignment.CourierAssignmentFixture.KATOWICE_COURIER;
import static com.warehouse.logisticsassignment.CourierAssignmentFixture.RUN_ID;
import static com.warehouse.logisticsassignment.CourierAssignmentFixture.WARSAW;
import static com.warehouse.logisticsassignment.CourierAssignmentFixture.awaitingCourierAtDestination;
import static com.warehouse.logisticsassignment.CourierAssignmentFixture.processingRun;
import static com.warehouse.logisticsassignment.CourierAssignmentFixture.DESTINATION_DEPARTMENT_ID;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.nullValue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyCollection;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class AssignmentRunProcessorTest {

    private static final String WORKER = "worker-1";

    private DepartmentAssignmentRunRepository runRepository;
    private AwaitingDeliveryServicePort awaitingDeliveryServicePort;
    private ShipmentServicePort shipmentServicePort;
    private CourierRosterLoader courierRosterLoader;
    private AssignmentRunMetrics metrics;
    private AssignmentRunProcessor processor;
    private DepartmentAssignmentRun run;

    @BeforeEach
    void setUp() {
        runRepository = mock(DepartmentAssignmentRunRepository.class);
        awaitingDeliveryServicePort = mock(AwaitingDeliveryServicePort.class);
        shipmentServicePort = mock(ShipmentServicePort.class);
        courierRosterLoader = mock(CourierRosterLoader.class);
        metrics = mock(AssignmentRunMetrics.class);
        final Clock clock = Clock.fixed(Instant.parse("2026-11-24T13:00:00Z"), WARSAW);
        processor = new AssignmentRunProcessor(runRepository, awaitingDeliveryServicePort, courierRosterLoader,
                new AssignmentBatchAssigner(awaitingDeliveryServicePort, shipmentServicePort, clock), metrics,
                TransactionOperations.withoutTransaction(), clock, WORKER, Duration.ofMinutes(5), 3, 10);
        run = processingRun();
        when(runRepository.claim(eq(RUN_ID), eq(WORKER), any(), any())).thenReturn(true);
        when(runRepository.findById(RUN_ID)).thenReturn(Optional.of(run));
        when(courierRosterLoader.load(DESTINATION_DEPARTMENT_ID))
                .thenReturn(new CourierRoster(List.of(KATOWICE_COURIER), Map.of()));
        when(awaitingDeliveryServicePort.assignCourier(any(), any())).thenReturn(true);
        when(shipmentServicePort.findRecipientPostalCodes(anyCollection())).thenReturn(Map.of(
                new ShipmentId(1L), "40-001", new ShipmentId(2L), "40-001", new ShipmentId(3L), "40-001"));
    }

    @Test
    void shouldNotProcessRunLeasedByAnotherWorker() {
        when(runRepository.claim(eq(RUN_ID), eq(WORKER), any(), any())).thenReturn(false);

        processor.process(RUN_ID);

        verify(runRepository, never()).findById(any());
    }

    @Test
    void shouldProcessBatchesWithKeysetCursorUntilWindowIsExhausted() {
        final AssignmentCandidate first = awaitingCourierAtDestination("d-1", new ShipmentId(1L));
        final AssignmentCandidate second = awaitingCourierAtDestination("d-2", new ShipmentId(2L));
        final AssignmentCandidate third = awaitingCourierAtDestination("d-3", new ShipmentId(3L));
        when(awaitingDeliveryServicePort.findAwaitingCourier(any()))
                .thenReturn(List.of(first, second))
                .thenReturn(List.of(third));
        final ArgumentCaptor<AwaitingCourierQuery> queries = ArgumentCaptor.forClass(AwaitingCourierQuery.class);

        processor.process(RUN_ID);

        verify(awaitingDeliveryServicePort, org.mockito.Mockito.times(2)).findAwaitingCourier(queries.capture());
        assertThat(queries.getAllValues().get(0).after(), nullValue());
        assertThat(queries.getAllValues().get(1).after(), equalTo(second.position()));
        assertThat(run.getStatus(), is(DepartmentAssignmentRunStatus.COMPLETED));
        assertThat(run.getSummary().assigned(), is(3L));
        assertThat(run.getSummary().batches(), is(2));
        verify(metrics).recordRun(any(), any());
    }

    @Test
    void shouldRegisterRetryAndKeepCommittedCursorWhenBatchFails() {
        final DepartmentAssignmentRun committed = processingRun();
        when(runRepository.findById(RUN_ID)).thenReturn(Optional.of(run)).thenReturn(Optional.of(committed));
        when(awaitingDeliveryServicePort.findAwaitingCourier(any())).thenThrow(new IllegalStateException("deadlock"));

        processor.process(RUN_ID);

        assertThat(committed.getStatus(), is(DepartmentAssignmentRunStatus.PENDING));
        assertThat(committed.getRetries(), is(1));
        assertThat(committed.getCursor(), nullValue());
        verify(runRepository).save(committed);
    }

    @Test
    void shouldStopRunWhenDepartmentHasNoCouriers() {
        when(courierRosterLoader.load(DESTINATION_DEPARTMENT_ID)).thenReturn(new CourierRoster(List.of(), Map.of()));

        processor.process(RUN_ID);

        assertThat(run.getStatus(), is(DepartmentAssignmentRunStatus.FAILED));
        verify(awaitingDeliveryServicePort, never()).findAwaitingCourier(any());
    }
}
