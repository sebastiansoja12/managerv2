package com.warehouse.logisticsassignment.application.service;

import com.warehouse.commonassets.identificator.DeliveryId;
import com.warehouse.commonassets.identificator.ShipmentId;
import com.warehouse.logisticsassignment.application.port.primary.result.AssignmentBatch;
import com.warehouse.logisticsassignment.application.port.secondary.AssignmentCandidate;
import com.warehouse.logisticsassignment.application.port.secondary.AwaitingDeliveryServicePort;
import com.warehouse.logisticsassignment.application.port.secondary.ShipmentServicePort;
import com.warehouse.logisticsassignment.domain.model.CourierRoster;
import com.warehouse.logisticsassignment.domain.vo.AssignmentRunSummary;
import com.warehouse.logisticsassignment.domain.vo.DeliveryAssignmentCursor;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Instant;
import java.util.List;
import java.util.Map;

import static com.warehouse.logisticsassignment.CourierAssignmentFixture.notAwaitingCourier;
import static com.warehouse.logisticsassignment.CourierAssignmentFixture.ARRIVED_AT;
import static com.warehouse.logisticsassignment.CourierAssignmentFixture.KATOWICE_COURIER;
import static com.warehouse.logisticsassignment.CourierAssignmentFixture.SECOND_KATOWICE_COURIER;
import static com.warehouse.logisticsassignment.CourierAssignmentFixture.WARSAW;
import static com.warehouse.logisticsassignment.CourierAssignmentFixture.awaitingCourierAtDestination;
import static com.warehouse.logisticsassignment.CourierAssignmentFixture.inTransit;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.is;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyCollection;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class AssignmentBatchAssignerTest {

    private static final ShipmentId FIRST = new ShipmentId(1L);
    private static final ShipmentId SECOND = new ShipmentId(2L);

    private ShipmentServicePort shipmentServicePort;
    private AwaitingDeliveryServicePort awaitingDeliveryServicePort;
    private AssignmentBatchAssigner assigner;
    private CourierRoster roster;

    @BeforeEach
    void setUp() {
        this.shipmentServicePort = mock(ShipmentServicePort.class);
        final Clock clock = Clock.fixed(Instant.parse("2026-11-24T13:00:00Z"), WARSAW);
        this.awaitingDeliveryServicePort = mock(AwaitingDeliveryServicePort.class);
        this.assigner = new AssignmentBatchAssigner(awaitingDeliveryServicePort, shipmentServicePort, clock);
        this.roster = new CourierRoster(List.of(KATOWICE_COURIER, SECOND_KATOWICE_COURIER), Map.of());
        when(awaitingDeliveryServicePort.assignCourier(any(), any())).thenReturn(true);
    }

    @Test
    void shouldAssignEligibleDelivery() {
        final AssignmentCandidate delivery = awaitingCourierAtDestination("d-1", FIRST);
        when(shipmentServicePort.findRecipientPostalCodes(anyCollection())).thenReturn(Map.of(FIRST, "40-001"));

        final AssignmentBatch batch = assigner.assign(List.of(delivery), null, 2, roster);

        assertThat(batch.summary(), equalTo(new AssignmentRunSummary(1, 1, 1, 0, 0, 0, 0, 0, 1)));
        assertThat(batch.maxEligibleAt(), equalTo(ARRIVED_AT.atZone(WARSAW).toInstant()));
        assertThat(batch.lastBatch(), is(true));
        verify(awaitingDeliveryServicePort).assignCourier(delivery, KATOWICE_COURIER);
    }

    @Test
    void shouldSkipDeliveryThatIsNotAtDestinationDepartment() {
        final AssignmentCandidate delivery = inTransit("d-1", FIRST);
        when(shipmentServicePort.findRecipientPostalCodes(anyCollection())).thenReturn(Map.of());

        final AssignmentBatch batch = assigner.assign(List.of(delivery), null, 2, roster);

        assertThat(batch.summary().skippedNotAtDepartment(), is(1L));
        assertThat(batch.summary().eligible(), is(0L));
        verify(awaitingDeliveryServicePort, never()).assignCourier(any(), any());
    }

    @Test
    void shouldNotTreatDeliveryNotAwaitingCourierAsEligible() {
        final AssignmentCandidate delivery = notAwaitingCourier("d-1", FIRST);
        when(shipmentServicePort.findRecipientPostalCodes(anyCollection())).thenReturn(Map.of());

        final AssignmentBatch batch = assigner.assign(List.of(delivery), null, 2, roster);

        assertThat(batch.summary().discovered(), is(1L));
        assertThat(batch.summary().eligible(), is(0L));
    }

    @Test
    void shouldCountDeliveryWithoutMatchingCourier() {
        final AssignmentCandidate delivery = awaitingCourierAtDestination("d-1", FIRST);
        when(shipmentServicePort.findRecipientPostalCodes(anyCollection())).thenReturn(Map.of(FIRST, "00-950"));

        final AssignmentBatch batch = assigner.assign(List.of(delivery), null, 2, roster);

        assertThat(batch.summary().noCourier(), is(1L));
        verify(awaitingDeliveryServicePort, never()).assignCourier(any(), any());
    }

    @Test
    void shouldCountInvalidDestinationAndContinueBatch() {
        final AssignmentCandidate withoutPostalCode = awaitingCourierAtDestination("d-1", FIRST);
        final AssignmentCandidate valid = awaitingCourierAtDestination("d-2", SECOND);
        when(shipmentServicePort.findRecipientPostalCodes(anyCollection()))
                .thenReturn(Map.of(FIRST, " ", SECOND, "40-002"));

        final AssignmentBatch batch = assigner.assign(List.of(withoutPostalCode, valid), null, 2, roster);

        assertThat(batch.summary().invalidDestination(), is(1L));
        assertThat(batch.summary().assigned(), is(1L));
        assertThat(batch.lastBatch(), is(false));
    }

    @Test
    void shouldCountConcurrentChangeWhenDeliveryChangedAfterItWasRead() {
        final AssignmentCandidate delivery = awaitingCourierAtDestination("d-1", FIRST);
        when(shipmentServicePort.findRecipientPostalCodes(anyCollection())).thenReturn(Map.of(FIRST, "40-001"));
        when(awaitingDeliveryServicePort.assignCourier(delivery, KATOWICE_COURIER)).thenReturn(false);

        final AssignmentBatch batch = assigner.assign(List.of(delivery), null, 2, roster);

        assertThat(batch.summary().skippedConcurrent(), is(1L));
        assertThat(batch.summary().assigned(), is(0L));
    }

    @Test
    void shouldKeepPreviousCursorForEmptyBatch() {
        final DeliveryAssignmentCursor previous = new DeliveryAssignmentCursor(ARRIVED_AT,
                new DeliveryId("d-9"));
        when(shipmentServicePort.findRecipientPostalCodes(anyCollection())).thenReturn(Map.of());

        final AssignmentBatch batch = assigner.assign(List.of(), previous, 2, roster);

        assertThat(batch.nextCursor(), equalTo(previous));
        assertThat(batch.lastBatch(), is(true));
    }
}
