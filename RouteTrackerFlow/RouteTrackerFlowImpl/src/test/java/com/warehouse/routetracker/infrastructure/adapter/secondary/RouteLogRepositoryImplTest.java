package com.warehouse.routetracker.infrastructure.adapter.secondary;

import static com.warehouse.routetracker.domain.model.RouteLogRecordFixture.CHANGED_AT;
import static com.warehouse.routetracker.domain.model.RouteLogRecordFixture.SHIPMENT_ID;
import static com.warehouse.routetracker.domain.model.RouteLogRecordFixture.TENANT_ID;
import static com.warehouse.routetracker.domain.model.RouteLogRecordFixture.change;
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
import com.warehouse.routetracker.domain.enumeration.ShipmentStatus;
import com.warehouse.routetracker.domain.model.RouteLogRecord;
import com.warehouse.routetracker.domain.vo.RouteLogRecordSnapshot;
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

    private static final ShipmentId LEGACY_SHIPMENT_ID = new ShipmentId(123456L);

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
        routeLogRecord.createShipmentEvent(change(ShipmentStatus.CREATED, CHANGED_AT));
        routeLogRecord.createShipmentEvent(change(ShipmentStatus.UNDELIVERABLE, CHANGED_AT.plusHours(1).withNano(123_456_789)));

        save(routeLogRecord);

        assertThat(snapshotOf(SHIPMENT_ID)).isEqualTo(routeLogRecord.snapshot());
    }

    @Test
    void shouldAppendEntryWithoutReplacingStoredOnes() {
        final RouteLogRecord routeLogRecord = routeLogRecord();
        routeLogRecord.createShipmentEvent(change(ShipmentStatus.CREATED, CHANGED_AT));
        save(routeLogRecord);
        final RouteLogRecord stored = routeLogRepository.findByShipmentId(SHIPMENT_ID).orElseThrow();

        stored.createShipmentEvent(change(ShipmentStatus.SENT, CHANGED_AT.plusHours(1)));
        save(stored);

        assertThat(snapshotOf(SHIPMENT_ID).routeLogRecordDetails()).hasSize(2)
                .startsWith(routeLogRecord.snapshot().routeLogRecordDetails().getFirst());
    }

    @Test
    void shouldReturnRouteLogOnlyToTenantThatOwnsIt() {
        final RouteLogRecord routeLogRecord = routeLogRecord();
        routeLogRecord.createShipmentEvent(change(ShipmentStatus.CREATED, CHANGED_AT));
        save(routeLogRecord);

        assertThat(routeLogRepository.findByShipmentId(SHIPMENT_ID, TENANT_ID)).isPresent();
        assertThat(routeLogRepository.findByShipmentId(SHIPMENT_ID, new TenantId(99L))).isEmpty();
    }

    @Test
    void shouldKeepLegacyColumnsWhenRouteLogIsUpdated() {
        final RouteLogRecord legacy = routeLogRepository.findByShipmentId(LEGACY_SHIPMENT_ID).orElseThrow();

        legacy.createShipmentEvent(change(ShipmentStatus.SENT, CHANGED_AT));
        save(legacy);

        assertThat(snapshotOf(LEGACY_SHIPMENT_ID).routeLogRecordDetails()).hasSize(2);
        assertThat(column("SELECT supplier_id FROM route_log_details WHERE id = 1")).isEqualTo(100L);
        assertThat(column("SELECT return_code FROM route_log WHERE shipment_id = 123456")).isEqualTo("ReturnCode1");
    }

    @Test
    void shouldPersistShipmentStatusAndProcessTypeAsText() {
        final RouteLogRecord routeLogRecord = routeLogRecord();
        routeLogRecord.createShipmentEvent(change(ShipmentStatus.UNDELIVERABLE, CHANGED_AT));

        save(routeLogRecord);

        assertThat(detailColumn("shipment_status")).isEqualTo("UNDELIVERABLE");
        assertThat(detailColumn("process_type")).isEqualTo("MISS");
    }

    private void save(final RouteLogRecord routeLogRecord) {
        routeLogRepository.createOrUpdate(routeLogRecord);
        entityManager.flush();
        entityManager.clear();
    }

    private RouteLogRecordSnapshot snapshotOf(final ShipmentId shipmentId) {
        return routeLogRepository.findByShipmentId(shipmentId).orElseThrow().snapshot();
    }

    private Object column(final String query) {
        return entityManager.createNativeQuery(query).getSingleResult();
    }

    private Object detailColumn(final String name) {
        return column("""
                SELECT d.%s FROM route_log_details d
                JOIN route_log r ON r.id = d.route_log_record_id
                WHERE r.shipment_id = 345678
                """.formatted(name));
    }
}
