package com.warehouse.routetracker.domain.model;

import static com.warehouse.routetracker.domain.model.RouteLogRecordFixture.CHANGED_AT;
import static com.warehouse.routetracker.domain.model.RouteLogRecordFixture.TARGET;
import static com.warehouse.routetracker.domain.model.RouteLogRecordFixture.TENANT_ID;
import static com.warehouse.routetracker.domain.model.RouteLogRecordFixture.change;
import static com.warehouse.routetracker.domain.model.RouteLogRecordFixture.palletChange;
import static com.warehouse.routetracker.domain.model.RouteLogRecordFixture.palletRouteLogRecord;
import static com.warehouse.routetracker.domain.model.RouteLogRecordFixture.routeLogRecord;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.Arrays;
import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import com.warehouse.routetracker.domain.enumeration.PalletStatus;
import com.warehouse.routetracker.domain.enumeration.ProcessType;
import com.warehouse.routetracker.domain.enumeration.ShipmentStatus;
import com.warehouse.routetracker.domain.exception.RouteLogChangeNotAllowedException;
import com.warehouse.routetracker.domain.vo.PalletChange;
import com.warehouse.routetracker.domain.vo.RouteLogRecordDetail;
import com.warehouse.routetracker.domain.vo.ShipmentChange;
import com.warehouse.routetracker.domain.vo.identifier.EventId;
import com.warehouse.routetracker.domain.vo.identifier.RouteLogRecordDetailId;
import com.warehouse.routetracker.domain.vo.identifier.RouteLogRecordId;
import com.warehouse.routetracker.domain.vo.identifier.TenantId;

class RouteLogRecordTest {

    @Test
    void shouldRecordShipmentChange() {
        final RouteLogRecord routeLogRecord = routeLogRecord();
        final ShipmentChange created = change(ShipmentStatus.CREATED, CHANGED_AT);

        routeLogRecord.createEvent(created);

        assertThat(routeLogRecord.snapshot().tenantId()).isEqualTo(TENANT_ID);
        assertThat(routeLogRecord.snapshot().target()).isEqualTo(TARGET);
        assertThat(routeLogRecord.snapshot().routeLogRecordDetails()).hasSize(1);
        final RouteLogRecordDetail detail = routeLogRecord.snapshot().routeLogRecordDetails().getFirst();
        assertThat(detail.id().value()).isPositive();
        assertThat(detail.change()).isEqualTo(created);
    }

    @Test
    void shouldIgnoreRedeliveredEvent() {
        final RouteLogRecord routeLogRecord = routeLogRecord();
        final EventId eventId = new EventId(UUID.randomUUID());

        routeLogRecord.createEvent(change(eventId, ShipmentStatus.SENT, CHANGED_AT));
        routeLogRecord.createEvent(change(eventId, ShipmentStatus.SENT, CHANGED_AT.plusMinutes(1)));

        assertThat(routeLogRecord.snapshot().routeLogRecordDetails()).hasSize(1);
    }

    @Test
    void shouldIgnoreSameChangePublishedTwice() {
        final RouteLogRecord routeLogRecord = routeLogRecord();

        routeLogRecord.createEvent(change(ShipmentStatus.REROUTE, CHANGED_AT));
        routeLogRecord.createEvent(change(ShipmentStatus.REROUTE, CHANGED_AT));

        assertThat(routeLogRecord.snapshot().routeLogRecordDetails()).hasSize(1);
    }

    @Test
    void shouldIgnoreSameChangeDifferingOnlyBelowStoredTimePrecision() {
        final RouteLogRecord routeLogRecord = routeLogRecord();

        routeLogRecord.createEvent(change(ShipmentStatus.REROUTE, CHANGED_AT.withNano(123_456_000)));
        routeLogRecord.createEvent(change(ShipmentStatus.REROUTE, CHANGED_AT.withNano(123_456_789)));

        assertThat(routeLogRecord.snapshot().routeLogRecordDetails()).hasSize(1);
    }

    @Test
    void shouldKeepSameStatusRecordedAtDifferentTimes() {
        final RouteLogRecord routeLogRecord = routeLogRecord();

        routeLogRecord.createEvent(change(ShipmentStatus.SENT, CHANGED_AT));
        routeLogRecord.createEvent(change(ShipmentStatus.SENT, CHANGED_AT.plusHours(1)));

        assertThat(routeLogRecord.snapshot().routeLogRecordDetails()).hasSize(2);
    }

    @Test
    void shouldOrderEntriesByChangeTimeWhenEventsArriveOutOfOrder() {
        final RouteLogRecord routeLogRecord = routeLogRecord();

        routeLogRecord.createEvent(change(ShipmentStatus.ACCEPTED, CHANGED_AT));
        routeLogRecord.createEvent(change(ShipmentStatus.CREATED, CHANGED_AT.minusHours(2)));

        assertThat(routeLogRecord.snapshot().routeLogRecordDetails())
                .extracting(detail -> detail.change().changedAt())
                .containsExactly(CHANGED_AT.minusHours(2), CHANGED_AT);
    }

    @Test
    void shouldIgnoreDuplicateOfEntryStoredWithoutEventId() {
        final RouteLogRecord routeLogRecord = RouteLogRecord.rehydrate(RouteLogRecordId.nextId(), TENANT_ID, TARGET, List.of(
                new RouteLogRecordDetail(RouteLogRecordDetailId.nextId(), change(null, ShipmentStatus.SENT, CHANGED_AT))));

        routeLogRecord.createEvent(change(ShipmentStatus.SENT, CHANGED_AT));

        assertThat(routeLogRecord.snapshot().routeLogRecordDetails()).hasSize(1);
    }

    @Test
    void shouldKeepDifferentChangesWithoutEventId() {
        final RouteLogRecord routeLogRecord = routeLogRecord();

        routeLogRecord.createEvent(change(null, ShipmentStatus.CREATED, CHANGED_AT));
        routeLogRecord.createEvent(change(null, ShipmentStatus.SENT, CHANGED_AT.plusHours(1)));

        assertThat(routeLogRecord.snapshot().routeLogRecordDetails()).hasSize(2);
    }

    @Test
    void shouldNotExposeModifiableEntries() {
        final List<RouteLogRecordDetail> routeLogRecordDetails = routeLogRecord().snapshot().routeLogRecordDetails();
        final RouteLogRecordDetail detail = new RouteLogRecordDetail(RouteLogRecordDetailId.nextId(),
                change(ShipmentStatus.CREATED, CHANGED_AT));

        assertThatThrownBy(() -> routeLogRecordDetails.add(detail)).isInstanceOf(UnsupportedOperationException.class);
    }

    @Test
    void shouldRejectChangeOfAnotherTargetType() {
        final RouteLogRecord palletRecord = palletRouteLogRecord();

        assertThatThrownBy(() -> palletRecord.createEvent(change(ShipmentStatus.CREATED, CHANGED_AT)))
                .isInstanceOf(RouteLogChangeNotAllowedException.class)
                .hasMessage("Change does not match the route log target");
        assertThat(palletRecord.snapshot().routeLogRecordDetails()).isEmpty();
        assertThatThrownBy(() -> routeLogRecord().createEvent(palletChange(PalletStatus.READY, CHANGED_AT)))
                .isInstanceOf(RouteLogChangeNotAllowedException.class);
    }

    @Test
    void shouldRejectChangeOfAnotherTenant() {
        final RouteLogRecord anotherTenantRecord = new RouteLogRecordFactory().open(new TenantId(99L), TARGET);
        final ShipmentChange created = change(ShipmentStatus.CREATED, CHANGED_AT);

        assertThatThrownBy(() -> anotherTenantRecord.createEvent(created))
                .isInstanceOf(RouteLogChangeNotAllowedException.class)
                .hasMessage("Change belongs to another tenant than the route log");
        assertThat(anotherTenantRecord.snapshot().routeLogRecordDetails()).isEmpty();
    }

    @Test
    void shouldRequireTenant() {
        final RouteLogRecordFactory routeLogRecordFactory = new RouteLogRecordFactory();

        assertThatThrownBy(() -> routeLogRecordFactory.open(null, TARGET)).isInstanceOf(NullPointerException.class);
    }

    @Test
    void shouldRecordPalletChangeOnce() {
        final RouteLogRecord palletRecord = palletRouteLogRecord();
        final PalletChange loaded = palletChange(PalletStatus.LOADED, CHANGED_AT);

        palletRecord.createEvent(loaded);
        palletRecord.createEvent(loaded);
        palletRecord.createEvent(palletChange(PalletStatus.LOADED, CHANGED_AT));

        assertThat(palletRecord.snapshot().routeLogRecordDetails()).hasSize(2);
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
        assertThat(change(shipmentStatus, CHANGED_AT).processType())
                .isEqualTo(processType);
    }

    @Test
    void shouldResolveProcessTypeForEveryStatus() {
        assertThat(Arrays.stream(ShipmentStatus.values())
                .map(status -> change(status, CHANGED_AT).processType()))
                .doesNotContainNull();
    }
}
