package com.warehouse.routetracker.infrastructure.adapter.secondary;

import static com.warehouse.routetracker.domain.model.RouteLogRecordFixture.CHANGED_AT;
import static com.warehouse.routetracker.domain.model.RouteLogRecordFixture.PALLET_TARGET;
import static com.warehouse.routetracker.domain.model.RouteLogRecordFixture.TARGET;
import static com.warehouse.routetracker.domain.model.RouteLogRecordFixture.TENANT_ID;
import static com.warehouse.routetracker.domain.model.RouteLogRecordFixture.change;
import static com.warehouse.routetracker.domain.model.RouteLogRecordFixture.palletChange;
import static com.warehouse.routetracker.domain.model.RouteLogRecordFixture.palletRouteLogRecord;
import static com.warehouse.routetracker.domain.model.RouteLogRecordFixture.routeLogRecord;
import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.TestExecutionListeners;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.test.context.support.DependencyInjectionTestExecutionListener;

import com.github.springtestdbunit.TransactionDbUnitTestExecutionListener;
import com.github.springtestdbunit.annotation.DatabaseSetup;
import com.warehouse.routetracker.configuration.RouteTrackerTestConfiguration;
import com.warehouse.routetracker.domain.enumeration.PalletStatus;
import com.warehouse.routetracker.domain.enumeration.RouteLogTargetType;
import com.warehouse.routetracker.domain.enumeration.ShipmentStatus;
import com.warehouse.routetracker.domain.model.RouteLogRecord;
import com.warehouse.routetracker.domain.model.RouteLogRecordFactory;
import com.warehouse.routetracker.domain.vo.RouteLogRecordSnapshot;
import com.warehouse.routetracker.domain.vo.RouteLogTarget;
import com.warehouse.routetracker.domain.vo.identifier.ShipmentId;
import com.warehouse.routetracker.domain.vo.identifier.TenantId;
import com.warehouse.routetracker.infrastructure.adapter.secondary.mapper.RouteLogPersistenceMapper;

import jakarta.persistence.EntityManager;

@ExtendWith(SpringExtension.class)
@DataJpaTest
@ContextConfiguration(classes = RouteTrackerTestConfiguration.class)
@TestExecutionListeners({DependencyInjectionTestExecutionListener.class, TransactionDbUnitTestExecutionListener.class})
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@DatabaseSetup("/dataset/routelogrecord_db.xml")
class RouteLogRepositoryImplTest {

    private static final RouteLogTarget LEGACY_TARGET = RouteLogTarget.shipment(new ShipmentId(123456L));

    @Autowired
    private RouteLogRecordReadRepository routeLogRecordReadRepository;

    @Autowired
    private EntityManager entityManager;

    private RouteLogRepositoryImpl routeLogRepository;

    @BeforeEach
    void setUp() {
        routeLogRepository = new RouteLogRepositoryImpl(routeLogRecordReadRepository, new RouteLogPersistenceMapper());
    }

    @Test
    void shouldRestoreSavedRouteLog() {
        final RouteLogRecord routeLogRecord = routeLogRecord();
        routeLogRecord.createEvent(change(ShipmentStatus.CREATED, CHANGED_AT));
        routeLogRecord.createEvent(change(ShipmentStatus.UNDELIVERABLE, CHANGED_AT.plusHours(1).withNano(123_456_789)));

        save(routeLogRecord);

        assertThat(snapshotOf(TARGET)).isEqualTo(routeLogRecord.snapshot());
    }

    @Test
    void shouldAppendEntryWithoutReplacingStoredOnes() {
        final RouteLogRecord routeLogRecord = routeLogRecord();
        routeLogRecord.createEvent(change(ShipmentStatus.CREATED, CHANGED_AT));
        save(routeLogRecord);
        final RouteLogRecord stored = routeLogRepository.findByTarget(TARGET, TENANT_ID).orElseThrow();

        stored.createEvent(change(ShipmentStatus.SENT, CHANGED_AT.plusHours(1)));
        save(stored);

        assertThat(snapshotOf(TARGET).routeLogRecordDetails()).hasSize(2)
                .startsWith(routeLogRecord.snapshot().routeLogRecordDetails().getFirst());
    }

    @Test
    void shouldReturnRouteLogOnlyToTenantThatOwnsIt() {
        final RouteLogRecord routeLogRecord = routeLogRecord();
        routeLogRecord.createEvent(change(ShipmentStatus.CREATED, CHANGED_AT));
        save(routeLogRecord);

        assertThat(routeLogRepository.findByTarget(TARGET, TENANT_ID)).isPresent();
        assertThat(routeLogRepository.findByTarget(TARGET, new TenantId(99L))).isEmpty();
    }

    @Test
    void shouldKeepSeparateHistoriesOfTenantsSharingTheSameTarget() {
        final TenantId anotherTenantId = new TenantId(99L);
        final RouteLogRecord anotherTenantRecord = new RouteLogRecordFactory().open(anotherTenantId, TARGET);
        final RouteLogRecord routeLogRecord = routeLogRecord();

        save(routeLogRecord);
        save(anotherTenantRecord);

        assertThat(snapshotOf(TARGET)).isEqualTo(routeLogRecord.snapshot());
        assertThat(routeLogRepository.findByTarget(TARGET, anotherTenantId).orElseThrow().snapshot())
                .isEqualTo(anotherTenantRecord.snapshot());
    }

    @Test
    void shouldKeepLegacyColumnsWhenRouteLogIsUpdated() {
        final RouteLogRecord legacy = routeLogRepository.findByTarget(LEGACY_TARGET, TENANT_ID).orElseThrow();

        legacy.createEvent(change(ShipmentStatus.SENT, CHANGED_AT));
        save(legacy);

        assertThat(snapshotOf(LEGACY_TARGET).routeLogRecordDetails()).hasSize(2);
        assertThat(column("SELECT supplier_id FROM route_log_details WHERE id = 1")).isEqualTo(100L);
        assertThat(column("SELECT return_code FROM route_log WHERE target_id = '123456'")).isEqualTo("ReturnCode1");
    }

    @Test
    void shouldPersistShipmentStatusAndProcessTypeAsText() {
        final RouteLogRecord routeLogRecord = routeLogRecord();
        routeLogRecord.createEvent(change(ShipmentStatus.UNDELIVERABLE, CHANGED_AT));

        save(routeLogRecord);

        assertThat(detailColumn("shipment_status")).isEqualTo("UNDELIVERABLE");
        assertThat(detailColumn("process_type")).isEqualTo("MISS");
    }

    @Test
    void shouldRestoreSavedPalletChange() {
        final RouteLogRecord palletRecord = palletRouteLogRecord();
        palletRecord.createEvent(palletChange(PalletStatus.IN_TRANSIT, CHANGED_AT));

        save(palletRecord);

        assertThat(snapshotOf(PALLET_TARGET)).isEqualTo(palletRecord.snapshot());
    }

    @Test
    void shouldKeepSeparateHistoriesOfTargetsSharingTheSameId() {
        final RouteLogTarget pallet = new RouteLogTarget(RouteLogTargetType.PALLET, TARGET.id());
        final RouteLogRecord shipmentRecord = routeLogRecord();
        final RouteLogRecord palletRecord = new RouteLogRecordFactory().open(TENANT_ID, pallet);

        save(shipmentRecord);
        save(palletRecord);

        assertThat(snapshotOf(TARGET).id()).isEqualTo(shipmentRecord.snapshot().id());
        assertThat(snapshotOf(pallet).id()).isEqualTo(palletRecord.snapshot().id());
    }

    private void save(final RouteLogRecord routeLogRecord) {
        routeLogRepository.createOrUpdate(routeLogRecord);
        entityManager.flush();
        entityManager.clear();
    }

    private RouteLogRecordSnapshot snapshotOf(final RouteLogTarget target) {
        return routeLogRepository.findByTarget(target, TENANT_ID).orElseThrow().snapshot();
    }

    private Object column(final String query) {
        return entityManager.createNativeQuery(query).getSingleResult();
    }

    private Object detailColumn(final String name) {
        return column("""
                SELECT d.%s FROM route_log_details d
                JOIN route_log r ON r.id = d.route_log_record_id
                WHERE r.target_id = '345678'
                """.formatted(name));
    }
}
