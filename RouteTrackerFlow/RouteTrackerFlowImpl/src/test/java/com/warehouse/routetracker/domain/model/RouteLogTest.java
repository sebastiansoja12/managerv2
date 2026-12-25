package com.warehouse.routetracker.domain.model;

import static com.warehouse.routetracker.domain.model.RouteLogFixture.CHANGED_AT;
import static com.warehouse.routetracker.domain.model.RouteLogFixture.SHIPMENT_ID;
import static com.warehouse.routetracker.domain.model.RouteLogFixture.change;
import static com.warehouse.routetracker.domain.model.RouteLogFixture.routeLog;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.Arrays;
import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import com.warehouse.routetracker.domain.enumeration.ProcessType;
import com.warehouse.routetracker.domain.enumeration.ShipmentStatus;
import com.warehouse.routetracker.domain.vo.RouteLogEntry;
import com.warehouse.routetracker.domain.vo.ShipmentChange;
import com.warehouse.routetracker.domain.vo.identifier.EventId;
import com.warehouse.routetracker.domain.vo.identifier.RouteLogEntryId;
import com.warehouse.routetracker.domain.vo.identifier.RouteLogId;

class RouteLogTest {

    @Test
    void shouldRecordShipmentChange() {
        final RouteLog routeLog = routeLog();
        final ShipmentChange created = change(ShipmentStatus.CREATED, CHANGED_AT);

        routeLog.record(created);

        assertThat(routeLog.snapshot().shipmentId()).isEqualTo(SHIPMENT_ID);
        assertThat(routeLog.snapshot().entries()).hasSize(1);
        final RouteLogEntry entry = routeLog.snapshot().entries().getFirst();
        assertThat(entry.id().value()).isPositive();
        assertThat(entry.change()).isEqualTo(created);
    }

    @Test
    void shouldIgnoreRedeliveredEvent() {
        final RouteLog routeLog = routeLog();
        final EventId eventId = new EventId(UUID.randomUUID());

        routeLog.record(change(eventId, ShipmentStatus.SENT, CHANGED_AT));
        routeLog.record(change(eventId, ShipmentStatus.SENT, CHANGED_AT.plusMinutes(1)));

        assertThat(routeLog.snapshot().entries()).hasSize(1);
    }

    @Test
    void shouldIgnoreSameChangePublishedTwice() {
        final RouteLog routeLog = routeLog();

        routeLog.record(change(ShipmentStatus.REROUTE, CHANGED_AT));
        routeLog.record(change(ShipmentStatus.REROUTE, CHANGED_AT));

        assertThat(routeLog.snapshot().entries()).hasSize(1);
    }

    @Test
    void shouldIgnoreSameChangeDifferingOnlyBelowStoredTimePrecision() {
        final RouteLog routeLog = routeLog();

        routeLog.record(change(ShipmentStatus.REROUTE, CHANGED_AT.withNano(123_456_000)));
        routeLog.record(change(ShipmentStatus.REROUTE, CHANGED_AT.withNano(123_456_789)));

        assertThat(routeLog.snapshot().entries()).hasSize(1);
    }

    @Test
    void shouldKeepSameStatusRecordedAtDifferentTimes() {
        final RouteLog routeLog = routeLog();

        routeLog.record(change(ShipmentStatus.SENT, CHANGED_AT));
        routeLog.record(change(ShipmentStatus.SENT, CHANGED_AT.plusHours(1)));

        assertThat(routeLog.snapshot().entries()).hasSize(2);
    }

    @Test
    void shouldOrderEntriesByChangeTimeWhenEventsArriveOutOfOrder() {
        final RouteLog routeLog = routeLog();

        routeLog.record(change(ShipmentStatus.ACCEPTED, CHANGED_AT));
        routeLog.record(change(ShipmentStatus.CREATED, CHANGED_AT.minusHours(2)));

        assertThat(routeLog.snapshot().entries())
                .extracting(entry -> entry.change().changedAt())
                .containsExactly(CHANGED_AT.minusHours(2), CHANGED_AT);
    }

    @Test
    void shouldIgnoreDuplicateOfEntryStoredWithoutEventId() {
        final RouteLog routeLog = RouteLog.rehydrate(RouteLogId.nextId(), SHIPMENT_ID, List.of(
                new RouteLogEntry(RouteLogEntryId.nextId(), change(null, ShipmentStatus.SENT, CHANGED_AT))));

        routeLog.record(change(ShipmentStatus.SENT, CHANGED_AT));

        assertThat(routeLog.snapshot().entries()).hasSize(1);
    }

    @Test
    void shouldKeepDifferentChangesWithoutEventId() {
        final RouteLog routeLog = routeLog();

        routeLog.record(change(null, ShipmentStatus.CREATED, CHANGED_AT));
        routeLog.record(change(null, ShipmentStatus.SENT, CHANGED_AT.plusHours(1)));

        assertThat(routeLog.snapshot().entries()).hasSize(2);
    }

    @Test
    void shouldNotExposeModifiableEntries() {
        final List<RouteLogEntry> entries = routeLog().snapshot().entries();
        final RouteLogEntry entry = new RouteLogEntry(RouteLogEntryId.nextId(),
                change(ShipmentStatus.CREATED, CHANGED_AT));

        assertThatThrownBy(() -> entries.add(entry)).isInstanceOf(UnsupportedOperationException.class);
    }

    @Test
    void shouldRejectChangeWithoutStatusOrTime() {
        assertThatThrownBy(() -> change(null, CHANGED_AT)).isInstanceOf(NullPointerException.class);
        assertThatThrownBy(() -> change(ShipmentStatus.CREATED, null)).isInstanceOf(NullPointerException.class);
    }

    @ParameterizedTest
    @CsvSource({
            "PLANNED, CREATED", "CREATED, CREATED", "PREPARED, CREATED", "ACCEPTED, CREATED",
            "REROUTE, REROUTE", "COLLECTED, ROUTE", "SENT, ROUTE", "OUT_FOR_DELIVERY, ROUTE",
            "HANDOVER, ROUTE", "DELIVERY, ROUTE", "LOST, ROUTE", "RETURN, RETURN",
            "REDIRECT, REDIRECT", "CANCELED, CANCELED", "UNDELIVERABLE, MISS"})
    void shouldResolveProcessType(final ShipmentStatus shipmentStatus, final ProcessType processType) {
        assertThat(new RouteLogEntry(RouteLogEntryId.nextId(), change(shipmentStatus, CHANGED_AT)).processType())
                .isEqualTo(processType);
    }

    @Test
    void shouldResolveProcessTypeForEveryStatus() {
        assertThat(Arrays.stream(ShipmentStatus.values())
                .map(status -> new RouteLogEntry(RouteLogEntryId.nextId(), change(status, CHANGED_AT)).processType()))
                .doesNotContainNull();
    }
}
