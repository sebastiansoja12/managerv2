package com.warehouse.delivery.infrastructure.adapter.secondary;

import com.warehouse.commonassets.enumeration.delivery.DeliveryStepStatus;
import static org.assertj.core.api.Assertions.tuple;
import com.warehouse.commonassets.enumeration.delivery.DeliveryStatus;
import com.warehouse.commonassets.identificator.DeliveryId;
import com.warehouse.delivery.application.listener.DeliveryChangeListener;
import com.warehouse.delivery.domain.event.DeliveryChanged;
import com.warehouse.delivery.domain.model.DeliveryFactory;
import com.warehouse.delivery.application.service.DeliveryChangeService;
import com.warehouse.delivery.application.service.DeliveryFinder;
import com.warehouse.delivery.domain.vo.DeliveryReadModelSnapshot;
import com.warehouse.delivery.application.port.primary.command.DeliveryReadFilter;
import com.warehouse.delivery.application.port.primary.command.DeliveryReadSort;
import com.warehouse.delivery.application.port.primary.command.DeliveryReadSortField;
import com.warehouse.delivery.application.port.primary.command.SearchDeliveriesCommand;
import com.warehouse.delivery.infrastructure.adapter.secondary.entity.DeliveryHistoryEntity;
import com.warehouse.delivery.infrastructure.adapter.secondary.entity.DeliveryReadEntity;
import com.warehouse.delivery.infrastructure.adapter.secondary.mapper.DeliveryHistoryEntityMapper;
import com.warehouse.delivery.infrastructure.adapter.secondary.mapper.DeliveryReadModelMapper;
import com.warehouse.delivery.application.port.primary.result.DeliveryHistoryEntry;
import com.warehouse.delivery.application.port.primary.result.DeliveryReadItem;
import com.warehouse.delivery.application.port.primary.result.DeliveryReadPage;
import com.warehouse.delivery.application.port.primary.DeliveryHistoryPort;
import com.warehouse.delivery.application.port.primary.DeliveryHistoryPortImpl;
import com.warehouse.delivery.application.port.primary.DeliveryPort;
import com.warehouse.delivery.application.port.primary.DeliveryPortImpl;
import com.warehouse.delivery.application.port.primary.DeliveryReadModelPort;
import com.warehouse.delivery.application.port.primary.DeliveryReadModelPortImpl;
import com.warehouse.delivery.domain.enumeration.DeliveryHistoryEventType;
import com.warehouse.delivery.domain.enumeration.DeliveryTargetType;
import static com.warehouse.delivery.CourierAssignmentFixture.*;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalTime;
import java.util.Map;
import java.util.stream.Stream;
import jakarta.persistence.EntityManager;
import com.warehouse.commonassets.identificator.PalletId;
import com.warehouse.commonassets.identificator.ShipmentId;
import com.warehouse.eventoutbox.application.port.secondary.DomainEventPublisher;
import com.warehouse.delivery.application.port.secondary.AssignmentRunMetrics;
import com.warehouse.delivery.application.port.secondary.CourierServicePort;
import com.warehouse.delivery.application.port.secondary.DepartmentAssignmentRunRepository;
import com.warehouse.delivery.application.port.secondary.ShipmentServicePort;
import com.warehouse.delivery.application.service.AssignmentBatchAssigner;
import com.warehouse.delivery.application.service.AssignmentRunProcessor;
import com.warehouse.delivery.application.service.CourierRosterLoader;
import com.warehouse.delivery.domain.enumeration.AssignmentWindowType;
import com.warehouse.delivery.domain.enumeration.CourierAssignmentDateField;
import com.warehouse.delivery.domain.enumeration.DepartmentAssignmentRunStatus;
import com.warehouse.delivery.domain.model.DepartmentAssignmentRun;
import com.warehouse.delivery.domain.service.DepartmentAssignmentRunFactory;
import com.warehouse.delivery.infrastructure.adapter.secondary.entity.DepartmentAssignmentRunEntity;
import com.warehouse.delivery.infrastructure.adapter.secondary.mapper.DepartmentAssignmentRunEntityMapper;
import com.warehouse.delivery.domain.vo.AssignmentWindow;
import com.warehouse.delivery.domain.vo.AwaitingCourierDelivery;
import com.warehouse.delivery.domain.vo.AwaitingCourierQuery;
import com.warehouse.delivery.domain.vo.DeliveryAssignmentCursor;
import com.warehouse.delivery.domain.vo.DeliveryTarget;
import com.warehouse.delivery.domain.vo.DeliveryTimeRange;
import static com.warehouse.delivery.domain.model.DeliveryFixture.*;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.nio.file.Path;
import java.sql.Connection;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.function.Supplier;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.DriverManagerDataSource;
import org.springframework.orm.jpa.JpaTransactionManager;
import org.springframework.orm.jpa.LocalContainerEntityManagerFactoryBean;
import org.springframework.orm.jpa.SharedEntityManagerCreator;
import org.springframework.orm.jpa.vendor.HibernateJpaVendorAdapter;
import org.springframework.orm.jpa.persistenceunit.PersistenceManagedTypes;
import org.springframework.transaction.support.TransactionTemplate;
import org.testcontainers.containers.PostgreSQLContainer;

import com.warehouse.commonassets.enumeration.HandoverPlace;
import com.warehouse.commonassets.enumeration.delivery.DeliveryAttemptResult;
import com.warehouse.commonassets.enumeration.delivery.DeliveryCancelReason;
import com.warehouse.commonassets.identificator.DepartmentId;
import com.warehouse.commonassets.identificator.SignatureId;
import com.warehouse.commonassets.identificator.TenantId;
import com.warehouse.commonassets.repository.BaseRepository;
import com.warehouse.commonassets.repository.TenantContextProvider;
import com.warehouse.commonassets.repository.TenantDetails;
import com.warehouse.delivery.application.port.secondary.DeliveryRepository;
import com.warehouse.delivery.domain.enumeration.DeliveryMethod;
import com.warehouse.delivery.domain.enumeration.PickupMethod;
import com.warehouse.delivery.domain.model.Delivery;
import com.warehouse.delivery.domain.vo.HandoverReceipt;
import com.warehouse.delivery.infrastructure.adapter.secondary.entity.DeliveryEntity;
import com.warehouse.delivery.infrastructure.adapter.secondary.entity.DeliveryStepEntity;
import com.warehouse.delivery.infrastructure.adapter.secondary.mapper.DeliveryEntityMapper;

import jakarta.persistence.EntityManagerFactory;
import liquibase.Contexts;
import liquibase.LabelExpression;
import liquibase.Liquibase;
import liquibase.database.jvm.JdbcConnection;
import liquibase.resource.DirectoryResourceAccessor;

class DeliveryRepositoryIntegrationTest {

    private static final PostgreSQLContainer<?> POSTGRESQL = new PostgreSQLContainer<>("postgres:16-alpine");
    private static final Path CHANGELOG_ROOT = Path.of("../../Application/src/main/resources");
    private static final TenantId TENANT_ID = new TenantId(1L);

    private static JdbcTemplate jdbcTemplate;
    private static TransactionTemplate transactionTemplate;
    private static DeliveryRepository deliveryRepository;
    private static DepartmentAssignmentRunRepository runRepository;
    private static DeliveryHistoryPort historyPort;
    private static DeliveryReadModelPort readModelPort;
    private static DeliveryPort deliveryPort;
    private static LocalContainerEntityManagerFactoryBean entityManagerFactoryBean;

    @BeforeAll
    static void startDatabase() throws Exception {
        POSTGRESQL.start();
        final DriverManagerDataSource dataSource = new DriverManagerDataSource(POSTGRESQL.getJdbcUrl(),
                POSTGRESQL.getUsername(), POSTGRESQL.getPassword());
        try (Connection connection = dataSource.getConnection()) {
            new Liquibase("changelog/db.changelog-master.xml", new DirectoryResourceAccessor(CHANGELOG_ROOT),
                    new JdbcConnection(connection)).update(new Contexts(), new LabelExpression());
        }
        entityManagerFactoryBean = new LocalContainerEntityManagerFactoryBean();
        entityManagerFactoryBean.setDataSource(dataSource);
        entityManagerFactoryBean.setJpaVendorAdapter(new HibernateJpaVendorAdapter());
        entityManagerFactoryBean.setManagedTypes(PersistenceManagedTypes.of(DeliveryEntity.class.getName(),
                DeliveryStepEntity.class.getName(), DepartmentAssignmentRunEntity.class.getName(),
                DeliveryHistoryEntity.class.getName(), DeliveryReadEntity.class.getName()));
        entityManagerFactoryBean.afterPropertiesSet();
        final EntityManagerFactory entityManagerFactory = entityManagerFactoryBean.getObject();
        final TenantContextProvider tenantContextProvider =
                () -> Optional.of(new TenantDetails(TENANT_ID, USER_ID, ORIGIN));
        jdbcTemplate = new JdbcTemplate(dataSource);
        transactionTemplate = new TransactionTemplate(new JpaTransactionManager(entityManagerFactory));
        final EntityManager entityManager = SharedEntityManagerCreator.createSharedEntityManager(entityManagerFactory);
        deliveryRepository = new DeliveryRepositoryImpl(new BaseRepository<>(entityManager, tenantContextProvider),
                new DeliveryEntityMapper());
        runRepository = new DepartmentAssignmentRunRepositoryImpl(
                new BaseRepository<>(entityManager, tenantContextProvider), new DepartmentAssignmentRunEntityMapper());
        historyPort = new DeliveryHistoryPortImpl(new DeliveryHistoryRepositoryImpl(
                new BaseRepository<>(entityManager, tenantContextProvider), new DeliveryHistoryEntityMapper()),
                tenantContextProvider);
        readModelPort = new DeliveryReadModelPortImpl(deliveryRepository, new DeliveryReadModelRepositoryImpl(
                new BaseRepository<>(entityManager, tenantContextProvider), new DeliveryReadModelMapper()),
                mock(DomainEventPublisher.class), Clock.systemUTC());
        final DeliveryChangeListener listener = new DeliveryChangeListener(historyPort, readModelPort);
        final DeliveryFinder deliveryFinder = new DeliveryFinder(deliveryRepository);
        deliveryPort = new DeliveryPortImpl(new DeliveryFactory(Clock.systemUTC()), deliveryFinder,
                new DeliveryChangeService(deliveryFinder, deliveryRepository,
                        event -> listener.handle((DeliveryChanged) event)));
    }

    @AfterAll
    static void stopDatabase() {
        entityManagerFactoryBean.destroy();
        POSTGRESQL.stop();
    }

    @BeforeEach
    void cleanDeliveries() {
        jdbcTemplate.update("DELETE FROM deliveries_history");
        jdbcTemplate.update("DELETE FROM deliveries_rd");
        jdbcTemplate.update("DELETE FROM deliveries");
        jdbcTemplate.update("DELETE FROM department_assignment_run");
    }

    @Test
    void shouldRestoreSavedDeliveryWithAllSteps() {
        final Delivery delivery = delivery(SHIPMENT, PickupMethod.LOCKER, DeliveryMethod.PICKUP_POINT, true);
        save(delivery);
        delivery.notifyCollected(BY_COURIER);
        delivery.notifyAcceptedAtDepartment(DESTINATION, BY_DEPARTMENT);
        delivery.assignCourier(COURIER);
        save(delivery);
        delivery.notifySentOut(BY_COURIER);
        delivery.notifyAttemptFailed(DeliveryAttemptResult.RECIPIENT_UNAVAILABLE, "Closed", BY_COURIER);
        delivery.correctAttemptResult(5, DeliveryAttemptResult.REJECTED);
        delivery.notifyDelivered(new SignatureId(3L), new HandoverReceipt(HandoverPlace.values()[0], "Anna", "Note"),
                BY_COURIER);
        save(delivery);

        assertThat(find(delivery).state()).isEqualTo(delivery.state());
        assertThat(find(delivery).snapshot().steps()).hasSize(6);
    }

    @Test
    void shouldAddStepToRestoredDelivery() {
        final Delivery delivery = palletDelivery();
        save(delivery);

        final Delivery restored = find(delivery);
        restored.notifyAcceptedAtDepartment(DESTINATION, BY_DEPARTMENT);
        save(restored);

        assertThat(find(delivery).snapshot().steps()).hasSize(2);
        assertThat(find(delivery).snapshot().currentDepartmentId()).isEqualTo(DESTINATION);
    }

    @Test
    void shouldRefuseToOverwriteNewerVersion() {
        final Delivery delivery = shipmentDelivery();
        save(delivery);
        final Delivery stale = find(delivery);
        delivery.assignCourier(COURIER);
        save(delivery);
        stale.assignCourier(OTHER_COURIER);

        assertThatThrownBy(() -> save(stale)).isInstanceOf(RuntimeException.class);

        assertThat(find(delivery).snapshot().carrier()).isEqualTo(COURIER);
    }

    @Test
    void shouldFindOnlyActiveDeliveryOfTarget() {
        final Delivery canceled = shipmentDelivery();
        canceled.notifyCanceled(DeliveryCancelReason.REROUTED);
        save(canceled);
        assertThat(findActiveByShipment()).isEmpty();
        assertThat(targetsWithCurrentDelivery()).isEmpty();

        final Delivery active = shipmentDelivery();
        save(active);

        assertThat(findActiveByShipment()).hasValueSatisfying(found ->
                assertThat(found.snapshot()).isEqualTo(active.snapshot()));
        assertThat(targetsWithCurrentDelivery()).containsExactly(SHIPMENT.id());
        assertThat(inTransaction(() -> deliveryRepository.findByTarget(SHIPMENT))).hasSize(2);
        assertThat(find(canceled).snapshot().cancelReason()).isEqualTo(DeliveryCancelReason.REROUTED);
    }

    @Test
    void shouldFindDeliveriesByDepartmentAndCourier() {
        final Delivery delivery = shipmentDelivery();
        delivery.assignCourier(COURIER);
        delivery.notifyCollected(BY_COURIER);
        save(delivery);

        assertThat(inTransaction(() -> deliveryRepository.findByDepartment(DESTINATION, 0, 10))).hasSize(1);
        assertThat(inTransaction(() -> deliveryRepository.findByDepartment(new DepartmentId(9L), 0, 10))).isEmpty();
        assertThat(inTransaction(() -> deliveryRepository.findActiveByDepartment(ORIGIN))).hasSize(1);
        assertThat(inTransaction(() -> deliveryRepository.findBySupplier(COURIER.supplierId(), 0, 10))).hasSize(1);
        assertThat(inTransaction(() -> deliveryRepository.findCollectedBy(COURIER.supplierId(), 0, 10))).hasSize(1);
        assertThat(inTransaction(() -> deliveryRepository.findRecent(0, 10))).hasSize(1);
        assertThat(inTransaction(() -> deliveryRepository.findAllCreatedBetween(CREATED_AT,
                CREATED_AT.plusDays(1)))).hasSize(1);
        assertThat(inTransaction(() -> deliveryRepository.countActiveByDepartment(DESTINATION))).isEqualTo(1);
        assertThat(inTransaction(() -> deliveryRepository.countActiveBySupplier(COURIER.supplierId()))).isEqualTo(1);
        assertThat(inTransaction(() -> deliveryRepository.countCreatedForDestinationBetween(DESTINATION, CREATED_AT,
                CREATED_AT.plusDays(1)))).isEqualTo(1);
    }

    @Test
    void shouldRefuseSecondActiveDeliveryOfSameTarget() {
        save(shipmentDelivery());

        assertThatThrownBy(() -> save(shipmentDelivery())).isInstanceOf(RuntimeException.class);

        assertThat(inTransaction(() -> deliveryRepository.findByTarget(SHIPMENT))).hasSize(1);
    }

    @Test
    void shouldNotTouchTablesOfPreviousModel() {
        create(SHIPMENT);

        assertThat(Stream.of("delivery", "delivery_step", "delivery_history", "delivery_rd")
                .map(table -> jdbcTemplate.queryForObject("SELECT count(*) FROM " + table, Integer.class)))
                .containsOnly(0);
    }

    @Test
    void shouldCreateRecipientAndRelationTables() {
        final Delivery previous = canceledDelivery();
        final Delivery next = shipmentDelivery();
        save(previous);
        save(next);
        final String previousId = previous.snapshot().deliveryId().getId();
        final String nextId = next.snapshot().deliveryId().getId();
        final String insertRelation = """
                INSERT INTO delivery_relation (from_delivery_id, to_delivery_id, reason, created_at, tenant_id)
                VALUES (?, ?, 'REROUTE', now(), 1)
                """;
        jdbcTemplate.update(insertRelation, previousId, nextId);
        jdbcTemplate.update("""
                INSERT INTO delivery_recipient (delivery_id, first_name, last_name, street, postal_code, city,
                                                country_code, telephone, email, tenant_id)
                VALUES (?, 'Anna', 'Nowak', 'Prosta 1', '00-001', 'Warszawa', 'PL', '500', 'anna@example.com', 1)
                """, nextId);

        assertThatThrownBy(() -> jdbcTemplate.update(insertRelation, previousId, nextId))
                .hasMessageContaining("pk_delivery_relation");
        assertThat(jdbcTemplate.queryForList("""
                SELECT table_name || '.' || column_name FROM information_schema.columns
                WHERE table_name IN ('delivery_missed_details', 'reject_reason')
                  AND column_name IN ('delivery_id', 'delivery_step_id')
                """, String.class)).containsExactlyInAnyOrderElementsOf(List.of(
                "delivery_missed_details.delivery_id", "delivery_missed_details.delivery_step_id",
                "reject_reason.delivery_id", "reject_reason.delivery_step_id"));
    }

    @Test
    void shouldFindDeliveriesAwaitingCourierPageByPage() {
        final List<Delivery> awaiting = List.of(awaitingCourierAtDestination(new ShipmentId(1L)),
                awaitingCourierAtDestination(new ShipmentId(2L)), awaitingCourierAtDestination(new ShipmentId(3L)));
        awaiting.forEach(DeliveryRepositoryIntegrationTest::save);
        save(assignedTo(new ShipmentId(4L), COURIER.supplierId()));
        save(delivery(DeliveryTarget.shipment(new ShipmentId(5L)), PickupMethod.COURIER,
                DeliveryMethod.PICKUP_POINT, false));
        save(palletDelivery());

        final List<AwaitingCourierDelivery> firstPage = findAwaiting(CourierAssignmentDateField.DESTINATION_ARRIVAL,
                null);
        final List<AwaitingCourierDelivery> secondPage = findAwaiting(CourierAssignmentDateField.DESTINATION_ARRIVAL,
                firstPage.getLast().position());

        assertThat(firstPage).hasSize(2);
        assertThat(secondPage).hasSize(1);
        assertThat(Stream.concat(firstPage.stream(), secondPage.stream())
                .map(found -> found.delivery().snapshot().deliveryId()))
                .containsExactlyInAnyOrderElementsOf(awaiting.stream()
                        .map(delivery -> delivery.snapshot().deliveryId()).toList());
        assertThat(firstPage).allSatisfy(found ->
                assertThat(found.position().eventTime()).isEqualTo(ARRIVED_AT));
        assertThat(findAwaiting(CourierAssignmentDateField.CREATION, null)).allSatisfy(found ->
                assertThat(found.position().eventTime()).isEqualTo(CREATED_AT));
    }

    @Test
    void shouldAssignCourierOnlyOnce() {
        final Delivery delivery = awaitingCourierAtDestination(new ShipmentId(1L));
        save(delivery);
        final Delivery first = find(delivery);
        final Delivery second = find(delivery);
        first.assignCourier(COURIER);
        second.assignCourier(OTHER_COURIER);

        assertThat(inTransaction(() -> deliveryRepository.assignCourier(first))).isTrue();
        assertThat(inTransaction(() -> deliveryRepository.assignCourier(second))).isFalse();

        assertThat(find(delivery).state()).isEqualTo(first.state());
    }

    @Test
    void shouldAssignCouriersInWholeDepartmentRun() {
        final Delivery awaiting = awaitingCourierAtDestination(new ShipmentId(1L));
        final Delivery inTransit = inTransit(new ShipmentId(2L));
        save(awaiting);
        save(inTransit);
        final Clock clock = Clock.fixed(Instant.parse("2026-11-24T13:00:00Z"), WARSAW);
        final DepartmentAssignmentRun run = new DepartmentAssignmentRunFactory(clock).create(
                config(AssignmentWindowType.ROLLING, LocalTime.MIN, LocalTime.MAX),
                new AssignmentWindow(Instant.parse("2026-11-24T07:00:00Z"), Instant.parse("2026-11-24T11:00:00Z"),
                        Instant.parse("2026-11-21T13:00:00Z")));
        transactionTemplate.executeWithoutResult(status -> runRepository.create(run));
        final CourierServicePort courierServicePort = mock(CourierServicePort.class);
        final ShipmentServicePort shipmentServicePort = mock(ShipmentServicePort.class);
        when(courierServicePort.findCouriers(DESTINATION)).thenReturn(List.of(KATOWICE_COURIER));
        when(shipmentServicePort.findRecipientPostalCodes(List.of(new ShipmentId(1L))))
                .thenReturn(Map.of(new ShipmentId(1L), "40-001"));

        new AssignmentRunProcessor(runRepository, deliveryRepository,
                new CourierRosterLoader(courierServicePort, deliveryRepository, transactionTemplate),
                new AssignmentBatchAssigner(deliveryRepository, shipmentServicePort,
                        mock(DomainEventPublisher.class), clock), mock(AssignmentRunMetrics.class),
                transactionTemplate, clock, "worker", Duration.ofMinutes(5), 3, 10).process(run.getRunId());

        final DepartmentAssignmentRun finished = inTransaction(() ->
                runRepository.findById(run.getRunId()).orElseThrow());
        assertThat(finished.getStatus()).isEqualTo(DepartmentAssignmentRunStatus.COMPLETED);
        assertThat(finished.getSummary().assigned()).isEqualTo(1);
        assertThat(finished.getSummary().skippedNotAtDepartment()).isEqualTo(1);
        assertThat(find(awaiting).snapshot().carrier().supplierId()).isEqualTo(KATOWICE_COURIER.supplierId());
        assertThat(find(inTransit).snapshot().carrier()).isNull();
    }

    @Test
    void shouldKeepHistoryAndReadModelTogetherWithDelivery() {
        final DeliveryId deliveryId = create(SHIPMENT);
        inTransaction(() -> deliveryPort.assignCourier(deliveryId, COURIER));
        inTransaction(() -> deliveryPort.notifyCollected(deliveryId, BY_COURIER));
        inTransaction(() -> deliveryPort.notifyAttemptFailed(deliveryId, DeliveryAttemptResult.REJECTED, null,
                BY_COURIER));

        final List<DeliveryHistoryEntry> history = inTransaction(() -> historyPort.findHistory(deliveryId));
        assertThat(history).extracting(DeliveryHistoryEntry::eventType).containsExactly(
                DeliveryHistoryEventType.ATTEMPT_RECORDED, DeliveryHistoryEventType.MODIFIED,
                DeliveryHistoryEventType.MODIFIED, DeliveryHistoryEventType.CREATED);
        assertThat(history).allSatisfy(entry -> assertThat(entry.userId()).isEqualTo(USER_ID));
        assertThat(history.getFirst().carrier()).isEqualTo(COURIER);
        assertThat(history.getFirst().collectedBy().supplierId()).isEqualTo(COURIER.supplierId());
        assertThat(history.getFirst().lastStepStatus()).isEqualTo(DeliveryStepStatus.ATTEMPT_FAILED);
        assertThat(history.getFirst().attemptResult()).isEqualTo(DeliveryAttemptResult.REJECTED);
        assertThat(history.getLast().status()).isEqualTo(DeliveryStatus.CREATED);
        assertThat(search(DeliveryReadFilter.none(), 0, 10).items()).hasSize(1).allSatisfy(item -> {
            assertThat(item.deliveryId()).isEqualTo(deliveryId);
            assertThat(item.status()).isEqualTo(DeliveryStatus.IN_PROGRESS);
            assertThat(item.lastStepStatus()).isEqualTo(DeliveryStepStatus.ATTEMPT_FAILED);
            assertThat(item.attemptResult()).isEqualTo(DeliveryAttemptResult.REJECTED);
            assertThat(item.supplierId()).isEqualTo(COURIER.supplierId());
            assertThat(item.destinationDepartmentId()).isEqualTo(DESTINATION);
            assertThat(item.stepCount()).isEqualTo(3);
        });
    }

    @Test
    void shouldLeaveNoHistoryNorReadModelWhenChangeIsRolledBack() {
        final DeliveryId deliveryId = transactionTemplate.execute(status -> {
            status.setRollbackOnly();
            return deliveryPort.createDelivery(command(SHIPMENT, PickupMethod.COURIER, DeliveryMethod.COURIER, false))
                    .deliveryId();
        });

        assertThat(inTransaction(() -> historyPort.findHistory(deliveryId))).isEmpty();
        assertThat(search(DeliveryReadFilter.none(), 0, 10).items()).isEmpty();
    }

    @Test
    void shouldFindDeliveriesByShipmentAndSortByTarget() {
        final DeliveryTarget ninth = DeliveryTarget.shipment(new ShipmentId(9L));
        final DeliveryTarget tenth = DeliveryTarget.shipment(new ShipmentId(10L));
        create(DeliveryTarget.pallet(new PalletId("9")));
        create(tenth);
        create(ninth);
        create(DeliveryTarget.shipment(new ShipmentId(11L)));
        final DeliveryReadFilter shipments = new DeliveryReadFilter(List.of(new ShipmentId(9L), new ShipmentId(10L)),
                null, null, false, false, null, null, null, null, null, null, false, null, null);

        final DeliveryReadPage page = inTransaction(() -> readModelPort.search(new SearchDeliveriesCommand(0, 10,
                shipments, new DeliveryReadSort(DeliveryReadSortField.TARGET, true))));

        assertThat(page.items()).extracting(DeliveryReadItem::target).containsExactly(ninth, tenth);
    }

    @Test
    void shouldFilterAndPageDeliveries() {
        final List<DeliveryId> shipments = Stream.of(1L, 2L, 3L)
                .map(id -> create(DeliveryTarget.shipment(new ShipmentId(id)))).toList();
        final DeliveryId pallet = create(PALLET);
        inTransaction(() -> deliveryPort.notifyCanceled(shipments.getFirst(), DeliveryCancelReason.MANUAL));
        jdbcTemplate.update("UPDATE deliveries_rd SET created_at = '2026-12-28 08:00:00'");

        assertThat(search(filter(null, DeliveryTargetType.PALLET, false), 0, 10).items())
                .extracting(DeliveryReadItem::deliveryId).containsExactly(pallet);
        assertThat(search(filter("pal-", null, false), 0, 10).items())
                .extracting(DeliveryReadItem::deliveryId).containsExactly(pallet);
        assertThat(search(filter(null, DeliveryTargetType.SHIPMENT, true), 0, 10).items())
                .extracting(DeliveryReadItem::deliveryId)
                .containsExactlyInAnyOrder(shipments.get(1), shipments.get(2));
        final DeliveryReadPage firstPage = search(DeliveryReadFilter.none(), 0, 3);
        final DeliveryReadPage secondPage = search(DeliveryReadFilter.none(), 1, 3);
        assertThat(firstPage.hasNext()).isTrue();
        assertThat(secondPage.hasNext()).isFalse();
        assertThat(Stream.concat(firstPage.items().stream(), secondPage.items().stream())
                .map(DeliveryReadItem::deliveryId))
                .containsExactlyInAnyOrderElementsOf(Stream.concat(shipments.stream(), Stream.of(pallet)).toList());
    }

    @Test
    void shouldRebuildMissingReadModelWithoutOverwritingNewerOne() {
        final Delivery missing = shipmentDelivery();
        save(missing);
        final Delivery newer = palletDelivery();
        save(newer);
        final Delivery changed = find(newer);
        changed.notifyAcceptedAtDepartment(DESTINATION, BY_DEPARTMENT);
        transactionTemplate.executeWithoutResult(status -> readModelPort.sync(
                new DeliveryReadModelSnapshot(changed.snapshot(), Instant.now().plusSeconds(60))));

        assertThat(inTransaction(() -> readModelPort.syncReadModels(CREATED_AT.toLocalDate(),
                CREATED_AT.toLocalDate()))).isEqualTo(2);

        assertThat(search(DeliveryReadFilter.none(), 0, 10).items())
                .extracting(item -> item.target().type(), DeliveryReadItem::stepCount)
                .containsExactlyInAnyOrder(tuple(DeliveryTargetType.SHIPMENT, 1), tuple(DeliveryTargetType.PALLET, 2));
    }

    private static DeliveryId create(final DeliveryTarget target) {
        return inTransaction(() -> deliveryPort.createDelivery(command(target, PickupMethod.COURIER,
                DeliveryMethod.COURIER, false))).deliveryId();
    }

    private static DeliveryReadPage search(final DeliveryReadFilter filter, final int page, final int size) {
        return inTransaction(() -> readModelPort.search(new SearchDeliveriesCommand(page, size, filter, null)));
    }

    private static DeliveryReadFilter filter(final String text, final DeliveryTargetType targetType,
                                             final boolean hideCanceled) {
        return new DeliveryReadFilter(null, text, null, hideCanceled, false, null, List.of(), targetType, null,
                null, null, false, null, null);
    }

    private static List<AwaitingCourierDelivery> findAwaiting(final CourierAssignmentDateField dateField,
                                                              final DeliveryAssignmentCursor after) {
        return inTransaction(() -> deliveryRepository.findAwaitingCourier(new AwaitingCourierQuery(DESTINATION,
                dateField, new DeliveryTimeRange(ARRIVED_AT.minusDays(1), CREATED_AT.plusDays(1)), after, 2)));
    }

    private static void save(final Delivery delivery) {
        transactionTemplate.executeWithoutResult(status -> deliveryRepository.createOrUpdate(delivery));
    }

    private static Delivery find(final Delivery delivery) {
        return inTransaction(() -> deliveryRepository.findById(delivery.snapshot().deliveryId()).orElseThrow());
    }

    private static Optional<Delivery> findActiveByShipment() {
        return inTransaction(() -> deliveryRepository.findActiveByTarget(SHIPMENT));
    }

    private static Set<String> targetsWithCurrentDelivery() {
        return inTransaction(() -> deliveryRepository.findTargetIdsWithCurrentDelivery(SHIPMENT.type(),
                Set.of(SHIPMENT.id())));
    }

    private static <T> T inTransaction(final Supplier<T> action) {
        return transactionTemplate.execute(status -> action.get());
    }
}
