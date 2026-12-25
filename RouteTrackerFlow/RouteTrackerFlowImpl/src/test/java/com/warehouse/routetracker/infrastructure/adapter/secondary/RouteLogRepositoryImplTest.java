package com.warehouse.routetracker.infrastructure.adapter.secondary;

import static com.warehouse.routetracker.domain.model.RouteLogFixture.CHANGED_AT;
import static com.warehouse.routetracker.domain.model.RouteLogFixture.SHIPMENT_ID;
import static com.warehouse.routetracker.domain.model.RouteLogFixture.TENANT_ID;
import static com.warehouse.routetracker.domain.model.RouteLogFixture.change;
import static com.warehouse.routetracker.domain.model.RouteLogFixture.routeLog;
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
import com.warehouse.routetracker.domain.model.RouteLog;
import com.warehouse.routetracker.domain.vo.RouteLogSnapshot;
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
    private RouteLogReadRepository routeLogReadRepository;

    @Autowired
    private EntityManager entityManager;

    private RouteLogRepositoryImpl routeLogRepository;

    @BeforeEach
    void setUp() {
        routeLogRepository = new RouteLogRepositoryImpl(routeLogReadRepository, new RouteLogPersistenceMapper());
    }

    @Test
    void shouldRestoreSavedRouteLog() {
        final RouteLog routeLog = routeLog();
        routeLog.record(change(ShipmentStatus.CREATED, CHANGED_AT));
        routeLog.record(change(ShipmentStatus.UNDELIVERABLE, CHANGED_AT.plusHours(1).withNano(123_456_789)));

        save(routeLog);

        assertThat(snapshotOf(SHIPMENT_ID)).isEqualTo(routeLog.snapshot());
    }

    @Test
    void shouldAppendEntryWithoutReplacingStoredOnes() {
        final RouteLog routeLog = routeLog();
        routeLog.record(change(ShipmentStatus.CREATED, CHANGED_AT));
        save(routeLog);
        final RouteLog stored = routeLogRepository.findByShipmentId(SHIPMENT_ID).orElseThrow();

        stored.record(change(ShipmentStatus.SENT, CHANGED_AT.plusHours(1)));
        save(stored);

        assertThat(snapshotOf(SHIPMENT_ID).entries()).hasSize(2)
                .startsWith(routeLog.snapshot().entries().getFirst());
    }

    @Test
    void shouldReturnRouteLogOnlyToTenantThatOwnsIt() {
        final RouteLog routeLog = routeLog();
        routeLog.record(change(ShipmentStatus.CREATED, CHANGED_AT));
        save(routeLog);

        assertThat(routeLogRepository.findByShipmentId(SHIPMENT_ID, TENANT_ID)).isPresent();
        assertThat(routeLogRepository.findByShipmentId(SHIPMENT_ID, new TenantId(99L))).isEmpty();
    }

    @Test
    void shouldKeepLegacyColumnsWhenRouteLogIsUpdated() {
        final RouteLog legacy = routeLogRepository.findByShipmentId(LEGACY_SHIPMENT_ID).orElseThrow();

        legacy.record(change(ShipmentStatus.SENT, CHANGED_AT));
        save(legacy);

        assertThat(snapshotOf(LEGACY_SHIPMENT_ID).entries()).hasSize(2);
        assertThat(column("SELECT supplier_id FROM route_log_details WHERE id = 1")).isEqualTo(100L);
        assertThat(column("SELECT return_code FROM route_log WHERE shipment_id = 123456")).isEqualTo("ReturnCode1");
    }

    @Test
    void shouldPersistShipmentStatusAndProcessTypeAsText() {
        final RouteLog routeLog = routeLog();
        routeLog.record(change(ShipmentStatus.UNDELIVERABLE, CHANGED_AT));

        save(routeLog);

        assertThat(entryColumn("shipment_status")).isEqualTo("UNDELIVERABLE");
        assertThat(entryColumn("process_type")).isEqualTo("MISS");
    }

    private void save(final RouteLog routeLog) {
        routeLogRepository.createOrUpdate(routeLog);
        entityManager.flush();
        entityManager.clear();
    }

    private RouteLogSnapshot snapshotOf(final ShipmentId shipmentId) {
        return routeLogRepository.findByShipmentId(shipmentId).orElseThrow().snapshot();
    }

    private Object column(final String query) {
        return entityManager.createNativeQuery(query).getSingleResult();
    }

    private Object entryColumn(final String name) {
        return column("""
                SELECT d.%s FROM route_log_details d
                JOIN route_log r ON r.id = d.route_log_record_id
                WHERE r.shipment_id = 345678
                """.formatted(name));
    }
}
