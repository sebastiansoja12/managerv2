package com.warehouse.delivery.infrastructure.adapter.secondary;

import static org.mockito.Mockito.doThrow;
import org.assertj.core.groups.Tuple;
import com.warehouse.delivery.application.port.primary.DeliverySignaturePort;
import com.warehouse.delivery.application.port.primary.DeliverySignaturePortImpl;
import com.warehouse.delivery.application.port.primary.command.RegisterRecipientSignatureCommand;
import com.warehouse.delivery.domain.model.Signature;
import com.warehouse.delivery.infrastructure.adapter.secondary.entity.SignatureEntity;
import com.warehouse.delivery.infrastructure.adapter.secondary.mapper.DeliveryRelationEntityMapper;
import com.warehouse.delivery.infrastructure.adapter.secondary.entity.DeliveryRelationEntity;
import com.warehouse.delivery.domain.model.DeriveDeliveryCommand;
import com.warehouse.commonassets.enumeration.delivery.DeliveryDerivationType;
import com.warehouse.delivery.domain.enumeration.DeliveryRelationType;
import com.warehouse.delivery.application.port.secondary.DeliveryRelationRepository;
import com.warehouse.delivery.application.service.DeliveryRelationService;
import com.warehouse.delivery.domain.exception.DeliveryModificationException;
import com.warehouse.commonassets.enumeration.delivery.DeliveryStepStatus;
import static org.assertj.core.api.Assertions.tuple;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.ArgumentMatchers.any;
import com.warehouse.commonassets.enumeration.delivery.DeliveryStatus;
import com.warehouse.commonassets.identificator.DeliveryId;
import com.warehouse.delivery.api.event.DeliveryChangedIntegrationEvent;
import com.warehouse.delivery.application.listener.DeliveryIntegrationEventTranslator;
import com.warehouse.delivery.infrastructure.adapter.primary.kafka.DeliveryHistoryEventListener;
import com.warehouse.delivery.infrastructure.adapter.primary.kafka.DeliveryReadModelEventListener;
import com.warehouse.delivery.infrastructure.adapter.primary.mapper.DeliveryHistoryEventMapper;
import com.warehouse.delivery.infrastructure.adapter.primary.mapper.DeliveryReadModelEventMapper;
import com.warehouse.delivery.infrastructure.adapter.secondary.mapper.DeliveryEventDataMapper;
import com.warehouse.delivery.domain.event.DeliveryChanged;
import com.warehouse.delivery.domain.event.DeliveryCreated;
import com.warehouse.delivery.domain.event.DeliveryAccepted;
import com.warehouse.delivery.domain.event.DeliveryModified;
import com.warehouse.delivery.domain.event.DeliveryAttemptRecorded;
import com.warehouse.delivery.domain.event.DeliveryCompleted;
import com.warehouse.delivery.domain.event.DeliveryCanceled;
import com.warehouse.delivery.domain.model.CreateDeliveryCommand;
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
import com.warehouse.commonassets.enumeration.delivery.DeliveryTargetType;
import static org.mockito.Mockito.mock;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.util.stream.Stream;
import jakarta.persistence.EntityManager;
import com.warehouse.commonassets.identificator.PalletId;
import com.warehouse.commonassets.identificator.ShipmentId;
import com.warehouse.eventoutbox.application.port.secondary.DomainEventPublisher;
import com.warehouse.delivery.domain.enumeration.CourierAssignmentDateField;
import com.warehouse.delivery.domain.vo.AwaitingCourierDelivery;
import com.warehouse.delivery.domain.vo.AwaitingCourierQuery;
import com.warehouse.delivery.domain.vo.DeliveryAssignmentCursor;
import com.warehouse.delivery.domain.vo.DeliveryTarget;
import com.warehouse.delivery.domain.vo.DeliveryTimeRange;
import static com.warehouse.delivery.domain.model.DeliveryFixture.*;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.sql.Connection;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.CyclicBarrier;
import java.util.concurrent.CompletableFuture;
import java.util.Set;
import java.util.function.Supplier;
import java.util.stream.IntStream;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.mockito.AdditionalAnswers;
import org.springframework.dao.DataIntegrityViolationException;
import org.junit.jupiter.api.Test;
import org.springframework.data.jpa.repository.support.JpaRepositoryFactory;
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
import com.warehouse.commonassets.enumeration.delivery.DeliveryMethod;
import com.warehouse.commonassets.enumeration.delivery.PickupMethod;
import com.warehouse.delivery.application.port.primary.DeliveryConsolidationPort;
import com.warehouse.delivery.application.port.primary.DeliveryConsolidationPortImpl;
import com.warehouse.delivery.domain.exception.DeliveryNotFoundException;
import com.warehouse.delivery.domain.model.Delivery;
import com.warehouse.delivery.domain.vo.DeliverySnapshot;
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
    private static DeliveryHistoryPort historyPort;
    private static DeliveryReadModelPort readModelPort;
    private static DeliverySignaturePort signaturePort;
    private static DeliveryHistoryEventListener historyListener;
    private static DeliveryChangedIntegrationEvent publishedEvent;
    private static DeliveryPort deliveryPort;
    private static DeliveryRelationService deliveryRelationService;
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
                DeliveryStepEntity.class.getName(), DeliveryRelationEntity.class.getName(),
                DeliveryHistoryEntity.class.getName(), DeliveryReadEntity.class.getName(),
                SignatureEntity.class.getName()));
        entityManagerFactoryBean.afterPropertiesSet();
        final EntityManagerFactory entityManagerFactory = entityManagerFactoryBean.getObject();
        final TenantContextProvider tenantContextProvider =
                () -> Optional.of(new TenantDetails(TENANT_ID, USER_ID, ORIGIN));
        jdbcTemplate = new JdbcTemplate(dataSource);
        transactionTemplate = new TransactionTemplate(new JpaTransactionManager(entityManagerFactory));
        final EntityManager entityManager = SharedEntityManagerCreator.createSharedEntityManager(entityManagerFactory);
        deliveryRepository = new DeliveryRepositoryImpl(new BaseRepository<>(entityManager, tenantContextProvider),
                new DeliveryEntityMapper());
        deliveryRelationService = new DeliveryRelationService(new DeliveryRelationRepositoryImpl(
                new BaseRepository<>(entityManager, tenantContextProvider), new DeliveryRelationEntityMapper()));
        final DeliveryFinder deliveryFinder = new DeliveryFinder(deliveryRepository);
        historyPort = new DeliveryHistoryPortImpl(deliveryFinder, new DeliveryHistoryRepositoryImpl(
                new BaseRepository<>(entityManager, tenantContextProvider), new DeliveryHistoryEntityMapper()));
        readModelPort = new DeliveryReadModelPortImpl(deliveryRepository, new DeliveryReadModelRepositoryImpl(
                new BaseRepository<>(entityManager, tenantContextProvider), new DeliveryReadModelMapper()),
                mock(DomainEventPublisher.class), Clock.systemUTC());
        historyListener = new DeliveryHistoryEventListener(historyPort, new DeliveryHistoryEventMapper());
        final DeliveryReadModelEventListener readModelListener = new DeliveryReadModelEventListener(readModelPort,
                new DeliveryReadModelEventMapper());
        final DeliveryIntegrationEventTranslator translator = new DeliveryIntegrationEventTranslator(
                new DeliveryEventDataMapper());
        signaturePort = new DeliverySignaturePortImpl(deliveryFinder, new SignatureRepositoryImpl(
                new JpaRepositoryFactory(entityManager).getRepository(DeliverySignatureReadRepository.class)));
        deliveryPort = new DeliveryPortImpl(new DeliveryFactory(Clock.systemUTC()), deliveryFinder,
                new DeliveryChangeService(deliveryFinder, deliveryRepository,
                        event -> {
                            publishedEvent = translate(translator, (DeliveryChanged) event);
                            publishedEvent.assignTenantContext(TENANT_ID, USER_ID, ORIGIN);
                            historyListener.handle(publishedEvent);
                            readModelListener.handle(publishedEvent);
                        }), deliveryRelationService);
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
    }

    @Test
    void shouldReadRecipientSignatureOfHandedOverDelivery() {
        final Delivery delivery = shipmentDelivery();
        delivery.notifyDelivered(new SignatureId(77L), null, BY_COURIER, at(1));
        save(delivery);
        jdbcTemplate.update("DELETE FROM signature");
        jdbcTemplate.update("""
                INSERT INTO signature (signature_id, signer_name, signed_at, signature_method, signature)
                VALUES (77, 'Anna', now(), 'HANDWRITTEN', 'drawing'::bytea)
                """);

        final Signature signature = inTransaction(() -> signaturePort.findSignature(delivery.deliveryId()))
                .orElseThrow();

        assertThat(signature.getSignerName()).isEqualTo("Anna");
        assertThat(new String(signature.getSignature(), StandardCharsets.UTF_8)).isEqualTo("drawing");
    }

    @Test
    void shouldStoreRecipientSignatureBeforeHandover() {
        final Delivery delivery = signedDelivery();
        save(delivery);
        jdbcTemplate.update("DELETE FROM signature");

        transactionTemplate.executeWithoutResult(status -> signaturePort.registerRecipientSignature(
                new RegisterRecipientSignatureCommand(SHIPMENT, new SignatureId(78L), "Anna", "drawing")));
        transactionTemplate.executeWithoutResult(status -> deliveryPort.notifyDelivered(SHIPMENT,
                new SignatureId(78L), null, BY_COURIER, at(1)));

        final Signature signature = inTransaction(() -> signaturePort.findSignature(delivery.deliveryId()))
                .orElseThrow();
        assertThat(signature.getSignerName()).isEqualTo("Anna");
        assertThat(new String(signature.getSignature(), StandardCharsets.UTF_8)).isEqualTo("drawing");
    }

    @Test
    void shouldRestoreSavedDeliveryWithAllSteps() {
        final Delivery delivery = delivery(SHIPMENT, PickupMethod.LOCKER, DeliveryMethod.PICKUP_POINT, true);
        save(delivery);
        delivery.notifyCollected(BY_COURIER, at(1));
        delivery.notifyAcceptedAtDepartment(DESTINATION, BY_DEPARTMENT, at(2));
        delivery.assignCourier(COURIER);
        save(delivery);
        delivery.notifySentOut(BY_COURIER, at(3));
        delivery.notifyAttemptFailed(DeliveryAttemptResult.RECIPIENT_UNAVAILABLE, "Closed", BY_COURIER);
        delivery.correctAttemptResult(stepId(delivery, 5), DeliveryAttemptResult.REJECTED);
        delivery.notifyDelivered(new SignatureId(3L), new HandoverReceipt(HandoverPlace.values()[0], "Anna", "Note"),
                BY_COURIER, at(4));
        save(delivery);

        assertThat(find(delivery).state()).isEqualTo(delivery.state());
        assertThat(find(delivery).snapshot().steps()).hasSize(6);
    }

    @Test
    void shouldAddStepToRestoredDelivery() {
        final Delivery delivery = palletDelivery();
        save(delivery);

        final Delivery restored = find(delivery);
        restored.notifyAcceptedAtDepartment(DESTINATION, BY_DEPARTMENT, at(1));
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
        canceled.notifyCanceled(DeliveryCancelReason.REROUTED, at(1));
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
        delivery.notifyCollected(BY_COURIER, at(1));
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
                VALUES (?, ?, 'CONTINUATION', now(), 1)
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
    void shouldKeepOneDeliveryWhenEventAndUserCreateItAtTheSameTime() throws Exception {
        final CreateDeliveryCommand automatic = command(SHIPMENT, PickupMethod.COURIER, DeliveryMethod.COURIER, false);
        final CreateDeliveryCommand manual = new CreateDeliveryCommand(SHIPMENT, automatic.origin(),
                automatic.destination(), null, automatic.conditions(), USER_ID, null);
        final CyclicBarrier bothChecked = new CyclicBarrier(2);
        final DeliveryRepository waitingRepository = mock(DeliveryRepository.class,
                AdditionalAnswers.delegatesTo(deliveryRepository));
        doAnswer(invocation -> {
            bothChecked.await(20, TimeUnit.SECONDS);
            deliveryRepository.createOrUpdate(invocation.getArgument(0));
            return null;
        }).when(waitingRepository).createOrUpdate(any());
        final DeliveryFinder finder = new DeliveryFinder(waitingRepository);
        final DeliveryPort port = new DeliveryPortImpl(new DeliveryFactory(Clock.systemUTC()), finder,
                new DeliveryChangeService(finder, waitingRepository, mock(DomainEventPublisher.class)),
                deliveryRelationService);

        final List<Throwable> failures = Stream.of(automatic, manual)
                .map(command -> CompletableFuture.runAsync(() -> inTransaction(() -> port.createDelivery(command))))
                .toList().stream()
                .map(creation -> creation.handle((created, failure) -> Optional.ofNullable(failure)).join())
                .flatMap(Optional::stream)
                .map(Throwable::getCause)
                .toList();

        assertThat(failures).hasSize(1).hasOnlyElementsOfType(DataIntegrityViolationException.class);
        assertThat(inTransaction(() -> deliveryRepository.findByTarget(SHIPMENT))).hasSize(1);
    }

    @Test
    void shouldMoveDeliveriesThroughPalletLoadingRevertAndUnloading() {
        final DeliveryTarget withdrawn = DeliveryTarget.shipment(new ShipmentId(11L));
        final DeliveryTarget missing = DeliveryTarget.shipment(new ShipmentId(12L));
        final List<DeliveryTarget> loaded = List.of(SHIPMENT, withdrawn, missing);
        final DepartmentId hub = new DepartmentId(7L);
        final DepartmentId newDestination = new DepartmentId(8L);
        final DeliveryFinder finder = new DeliveryFinder(deliveryRepository);
        final DeliveryChangeService changes =
                new DeliveryChangeService(finder, deliveryRepository, mock(DomainEventPublisher.class));
        final DeliveryFactory factory = new DeliveryFactory(Clock.systemUTC());
        final DeliveryPort deliveries = new DeliveryPortImpl(factory, finder, changes, deliveryRelationService);
        final DeliveryConsolidationPort consolidation =
                new DeliveryConsolidationPortImpl(factory, finder, changes,
                        mock(DomainEventPublisher.class), Clock.systemUTC());
        loaded.forEach(target -> inTransaction(() -> deliveries.createDelivery(
                command(target, PickupMethod.COURIER, DeliveryMethod.COURIER, true))));

        transactionTemplate.executeWithoutResult(status -> consolidation.consolidate(load(10), loaded));
        transactionTemplate.executeWithoutResult(status -> consolidation.consolidate(load(10), loaded));
        assertThat(latest(PALLET).status()).isEqualTo(DeliveryStatus.CREATED);
        assertThat(latest(SHIPMENT).cancelReason()).isEqualTo(DeliveryCancelReason.CONSOLIDATED);

        transactionTemplate.executeWithoutResult(status -> consolidation.notifyConsolidationCanceled(PALLET,
                DeliveryCancelReason.PALLET_LOADING_REVERTED, loaded, USER_ID, at(20)));
        assertThat(latest(PALLET).cancelReason()).isEqualTo(DeliveryCancelReason.PALLET_LOADING_REVERTED);
        assertThat(latest(SHIPMENT).status()).isEqualTo(DeliveryStatus.CREATED);

        transactionTemplate.executeWithoutResult(status -> consolidation.consolidate(load(30), loaded));
        transactionTemplate.executeWithoutResult(status -> {
            deliveries.notifyCanceled(withdrawn, DeliveryCancelReason.SHIPMENT_WITHDRAWN, at(40));
            deliveries.changeDestinationDepartment(SHIPMENT, newDestination, at(40));
            deliveries.changeDepartments(PALLET, ORIGIN, newDestination, at(40));
        });
        IntStream.range(0, 2).forEach(repetition -> transactionTemplate.executeWithoutResult(status ->
                consolidation.notifyConsolidationCompleted(PALLET, hub, List.of(SHIPMENT, withdrawn), USER_ID,
                        at(50))));

        assertThat(latest(PALLET).status()).isEqualTo(DeliveryStatus.CLOSED);
        assertThat(latest(PALLET).destination().departmentId()).isEqualTo(newDestination);
        assertThat(latest(PALLET).currentDepartmentId()).isEqualTo(hub);
        assertThat(latest(PALLET).steps().getLast().location().departmentId()).isEqualTo(hub);
        assertThat(inTransaction(() -> deliveryRepository.findByTarget(PALLET))).hasSize(2);
        final DeliverySnapshot resumed = latest(SHIPMENT);
        assertThat(resumed.status()).isEqualTo(DeliveryStatus.IN_PROGRESS);
        assertThat(resumed.origin().departmentId()).isEqualTo(ORIGIN);
        assertThat(resumed.destination().departmentId()).isEqualTo(newDestination);
        assertThat(resumed.currentDepartmentId()).isEqualTo(hub);
        assertThat(resumed.conditions().signatureRequired()).isTrue();
        assertThat(inTransaction(() -> deliveryRepository.findByTarget(SHIPMENT))).hasSize(3);
        assertThat(latest(withdrawn).cancelReason()).isEqualTo(DeliveryCancelReason.SHIPMENT_WITHDRAWN);
        assertThat(latest(missing).cancelReason()).isEqualTo(DeliveryCancelReason.CONSOLIDATED);
    
        transactionTemplate.executeWithoutResult(status -> consolidation.consolidate(load(60), List.of(SHIPMENT)));

        assertThat(latest(PALLET).status()).isEqualTo(DeliveryStatus.CREATED);
        assertThat(inTransaction(() -> deliveryRepository.findByTarget(PALLET))).hasSize(3);
        assertThat(latest(SHIPMENT).cancelReason()).isEqualTo(DeliveryCancelReason.CONSOLIDATED);
    }

    @Test
    void shouldKeepShipmentOnNextPalletWhenUnloadingOfPreviousOneArrivesLate() {
        final DeliveryTarget nextPallet = DeliveryTarget.pallet(new PalletId("PAL-2"));
        final DepartmentId hub = new DepartmentId(7L);
        final DeliveryConsolidationPort consolidation = consolidation();
        save(shipmentDelivery());

        transactionTemplate.executeWithoutResult(status -> consolidation.consolidate(load(10), List.of(SHIPMENT)));
        transactionTemplate.executeWithoutResult(status -> consolidation.consolidate(command(nextPallet,
                PickupMethod.DEPARTMENT, DeliveryMethod.DEPARTMENT, false, at(30)), List.of(SHIPMENT)));
        transactionTemplate.executeWithoutResult(status -> consolidation.notifyConsolidationCompleted(PALLET, hub,
                List.of(SHIPMENT), USER_ID, at(20)));

        assertThat(latest(PALLET).status()).isEqualTo(DeliveryStatus.CLOSED);
        assertThat(latest(SHIPMENT).cancelReason()).isEqualTo(DeliveryCancelReason.CONSOLIDATED);

        transactionTemplate.executeWithoutResult(status -> consolidation.notifyConsolidationCompleted(nextPallet,
                DESTINATION, List.of(SHIPMENT), USER_ID, at(40)));
        assertThat(latest(SHIPMENT).currentDepartmentId()).isEqualTo(DESTINATION);
    }

    @Test
    void shouldResumeOnlyShipmentsLeftBehindWhenRevertArrivesAfterNextLoading() {
        final DeliveryTarget leftBehind = DeliveryTarget.shipment(new ShipmentId(11L));
        final DeliveryConsolidationPort consolidation = consolidation();
        save(shipmentDelivery());
        save(delivery(leftBehind, PickupMethod.COURIER, DeliveryMethod.COURIER, false));

        transactionTemplate.executeWithoutResult(status -> consolidation.consolidate(load(10),
                List.of(SHIPMENT, leftBehind)));
        transactionTemplate.executeWithoutResult(status -> consolidation.consolidate(load(30), List.of(SHIPMENT)));
        transactionTemplate.executeWithoutResult(status -> consolidation.notifyConsolidationCanceled(PALLET,
                DeliveryCancelReason.PALLET_LOADING_REVERTED, List.of(SHIPMENT, leftBehind), USER_ID, at(20)));

        assertThat(latest(PALLET).status()).isEqualTo(DeliveryStatus.CREATED);
        assertThat(latest(SHIPMENT).cancelReason()).isEqualTo(DeliveryCancelReason.CONSOLIDATED);
        assertThat(latest(leftBehind).status()).isEqualTo(DeliveryStatus.CREATED);
    }

    @Test
    void shouldRetryUnloadingWhenLoadingHasNotArrivedYet() {
        final DeliveryConsolidationPort consolidation = consolidation();
        save(shipmentDelivery());
        transactionTemplate.executeWithoutResult(status -> consolidation.consolidate(load(10), List.of(SHIPMENT)));
        transactionTemplate.executeWithoutResult(status -> consolidation.notifyConsolidationCanceled(PALLET,
                DeliveryCancelReason.PALLET_LOADING_REVERTED, List.of(SHIPMENT), USER_ID, at(20)));

        assertThatThrownBy(() -> transactionTemplate.executeWithoutResult(status ->
                consolidation.notifyConsolidationCompleted(PALLET, DESTINATION, List.of(SHIPMENT), USER_ID, at(40))))
                .isInstanceOf(DeliveryModificationException.class);

        transactionTemplate.executeWithoutResult(status -> consolidation.consolidate(load(30), List.of(SHIPMENT)));
        transactionTemplate.executeWithoutResult(status -> consolidation.notifyConsolidationCompleted(PALLET,
                DESTINATION, List.of(SHIPMENT), USER_ID, at(40)));
        assertThat(latest(SHIPMENT).currentDepartmentId()).isEqualTo(DESTINATION);
    }

    @Test
    void shouldNotCancelManualDeliveryWhenOldCancellationIsRepeated() {
        final CreateDeliveryCommand automatic = command(SHIPMENT, PickupMethod.COURIER, DeliveryMethod.COURIER, false);
        inTransaction(() -> deliveryPort.createDelivery(automatic));
        transactionTemplate.executeWithoutResult(status -> deliveryPort.notifyCanceled(SHIPMENT,
                DeliveryCancelReason.SHIPMENT_WITHDRAWN, at(10)));
        inTransaction(() -> deliveryPort.createDelivery(new CreateDeliveryCommand(SHIPMENT, automatic.origin(),
                automatic.destination(), null, automatic.conditions(), USER_ID, null)));

        transactionTemplate.executeWithoutResult(status -> deliveryPort.notifyCanceled(SHIPMENT,
                DeliveryCancelReason.SHIPMENT_WITHDRAWN, at(10)));

        assertThat(latest(SHIPMENT).status()).isEqualTo(DeliveryStatus.CREATED);
    }

    private static DeliveryConsolidationPort consolidation() {
        final DeliveryFinder finder = new DeliveryFinder(deliveryRepository);
        return new DeliveryConsolidationPortImpl(new DeliveryFactory(Clock.systemUTC()), finder,
                new DeliveryChangeService(finder, deliveryRepository, mock(DomainEventPublisher.class)),
                mock(DomainEventPublisher.class), Clock.systemUTC());
    }

    private static CreateDeliveryCommand load(final int second) {
        return command(PALLET, PickupMethod.DEPARTMENT, DeliveryMethod.DEPARTMENT, false, at(second));
    }

    private static Instant at(final int second) {
        return REQUESTED_AT.plusSeconds(second);
    }

    @Test
    void shouldNotLoadPalletPartiallyWhenShipmentHasNoDeliveryYet() {
        final DeliveryFinder finder = new DeliveryFinder(deliveryRepository);
        final DeliveryConsolidationPort consolidation = new DeliveryConsolidationPortImpl(
                new DeliveryFactory(Clock.systemUTC()), finder,
                new DeliveryChangeService(finder, deliveryRepository, mock(DomainEventPublisher.class)),
                mock(DomainEventPublisher.class), Clock.systemUTC());
        save(shipmentDelivery());

        assertThatThrownBy(() -> transactionTemplate.executeWithoutResult(status -> consolidation.consolidate(
                command(PALLET, PickupMethod.DEPARTMENT, DeliveryMethod.DEPARTMENT, false),
                List.of(SHIPMENT, DeliveryTarget.shipment(new ShipmentId(99L))))))
                .isInstanceOf(DeliveryNotFoundException.class);

        assertThat(latest(SHIPMENT).status()).isEqualTo(DeliveryStatus.CREATED);
        assertThat(inTransaction(() -> deliveryRepository.findByTarget(PALLET))).isEmpty();
    }

    @Test
    void shouldStoreHistoryAndReadModelOfChangedDelivery() {
        final DeliveryId deliveryId = create(SHIPMENT);
        transactionTemplate.executeWithoutResult(status -> deliveryPort.assignCourier(deliveryId, COURIER));
        transactionTemplate.executeWithoutResult(status -> deliveryPort.notifyCollected(SHIPMENT, BY_COURIER, at(10)));
        transactionTemplate.executeWithoutResult(status -> deliveryPort.notifyAttemptFailed(deliveryId,
                DeliveryAttemptResult.REJECTED, null, BY_COURIER));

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
    void shouldStoreHistoryOfRepeatedEventOnce() {
        final DeliveryId deliveryId = create(SHIPMENT);

        transactionTemplate.executeWithoutResult(status -> historyListener.handle(publishedEvent));

        assertThat(inTransaction(() -> historyPort.findHistory(deliveryId))).hasSize(1);
    }

    @Test
    void shouldFindDeliveriesByTargetsAndSortByTarget() {
        final DeliveryTarget ninth = DeliveryTarget.shipment(new ShipmentId(9L));
        final DeliveryTarget tenth = DeliveryTarget.shipment(new ShipmentId(10L));
        create(DeliveryTarget.pallet(new PalletId("9")));
        create(tenth);
        create(ninth);
        create(DeliveryTarget.shipment(new ShipmentId(11L)));
        final DeliveryReadFilter shipments = new DeliveryReadFilter(List.of(ninth, tenth),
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
        transactionTemplate.executeWithoutResult(status -> deliveryPort.notifyCanceled(
                DeliveryTarget.shipment(new ShipmentId(1L)), DeliveryCancelReason.MANUAL, at(10)));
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
    void shouldApplyEveryFilterAndSortField() {
        final DeliveryId rejected = create(SHIPMENT);
        transactionTemplate.executeWithoutResult(status -> deliveryPort.notifyAttemptFailed(rejected,
                DeliveryAttemptResult.REJECTED, null, BY_COURIER));
        final DeliveryId accepted = create(PALLET);
        transactionTemplate.executeWithoutResult(status -> deliveryPort.notifyAcceptedAtDepartment(PALLET,
                DESTINATION, BY_DEPARTMENT, at(10)));
        jdbcTemplate.update("UPDATE deliveries_rd SET created_at = '2026-12-28 08:00:00'");
        jdbcTemplate.update("UPDATE deliveries_rd SET destination_department_id = NULL, "
                + "destination_method = 'DEPARTMENT', created_at = '2026-12-20 23:59:59' WHERE id = ?", accepted.getId());
        final LocalDate twentieth = LocalDate.of(2026, 12, 20);

        assertFound(new DeliveryReadFilter(null, null, null, false, false, List.of(DeliveryStepStatus.ACCEPTED), null,
                null, null, null, null, false, null, null), accepted);
        assertFound(new DeliveryReadFilter(null, null, null, false, false, null,
                List.of(DeliveryAttemptResult.REJECTED), null, null, null, null, false, null, null), rejected);
        assertFound(new DeliveryReadFilter(null, null, null, false, false, null, null, null,
                DeliveryMethod.DEPARTMENT, null, null, false, null, null), accepted);
        assertFound(new DeliveryReadFilter(null, null, null, false, false, null, null, null, null, DESTINATION, null,
                false, null, null), rejected);
        assertFound(new DeliveryReadFilter(null, null, null, false, false, null, null, null, null, null, DESTINATION,
                false, null, null), accepted);
        assertFound(new DeliveryReadFilter(null, null, null, false, false, null, null, null, null, null, null, true,
                null, null), accepted);
        assertFound(new DeliveryReadFilter(null, null, null, false, false, null, null, null, null, null, null, false,
                twentieth, twentieth), accepted);
        transactionTemplate.executeWithoutResult(status -> deliveryPort.notifyDelivered(SHIPMENT, null, null,
                BY_COURIER, at(10)));
        assertFound(new DeliveryReadFilter(null, null, List.of(DeliveryStatus.CLOSED), false, false, null, null, null,
                null, null, null, false, null, null), rejected);
        assertFound(new DeliveryReadFilter(null, null, null, false, true, null, null, null, null, null, null, false,
                null, null), accepted);
        assertThat(DeliveryReadSortField.values()).allSatisfy(field -> assertThat(inTransaction(() -> readModelPort
                .search(new SearchDeliveriesCommand(0, 10, null, new DeliveryReadSort(field, true)))).items())
                .hasSize(2));
    }

    @Test
    void shouldRebuildMissingReadModelWithoutOverwritingNewerOne() {
        final Delivery missing = shipmentDelivery();
        save(missing);
        final Delivery newer = palletDelivery();
        save(newer);
        final Delivery changed = find(newer);
        changed.notifyAcceptedAtDepartment(DESTINATION, BY_DEPARTMENT, at(1));
        transactionTemplate.executeWithoutResult(status -> readModelPort.sync(
                new DeliveryReadModelSnapshot(changed.snapshot(), Instant.now().plusSeconds(60))));

        assertThat(inTransaction(() -> readModelPort.syncReadModels(CREATED_AT.toLocalDate(),
                CREATED_AT.toLocalDate()))).isEqualTo(2);

        assertThat(search(DeliveryReadFilter.none(), 0, 10).items())
                .extracting(item -> item.target().type(), DeliveryReadItem::stepCount)
                .containsExactlyInAnyOrder(tuple(DeliveryTargetType.SHIPMENT, 1), tuple(DeliveryTargetType.PALLET, 2));
    }

    @Test
    void shouldStoreNewDestinationDepartmentInSameDelivery() {
        final DepartmentId newDestination = new DepartmentId(8L);
        final DeliveryId deliveryId = create(SHIPMENT);

        IntStream.range(0, 2).forEach(repetition -> transactionTemplate.executeWithoutResult(status ->
                deliveryPort.changeDestinationDepartment(SHIPMENT, newDestination, at(10))));

        assertThat(inTransaction(() -> deliveryRepository.findByTarget(SHIPMENT))).hasSize(1);
        assertThat(latest(SHIPMENT).deliveryId()).isEqualTo(deliveryId);
        assertThat(latest(SHIPMENT).destination().departmentId()).isEqualTo(newDestination);
        assertThat(latest(SHIPMENT).status()).isEqualTo(DeliveryStatus.CREATED);
        assertThat(relations(deliveryId)).isEmpty();
    }

    @Test
    void shouldLinkReturnedDeliveryOnce() {
        final DeliveryTarget returned = DeliveryTarget.shipment(new ShipmentId(43L));
        final DeliveryId earlier = create(SHIPMENT);
        final DeriveDeliveryCommand command = new DeriveDeliveryCommand(returned, SHIPMENT,
                DeliveryDerivationType.RETURN, ORIGIN, false, USER_ID, at(10));

        final DeliveryId later = inTransaction(() -> deliveryPort.createDerivedDelivery(command));
        inTransaction(() -> deliveryPort.createDerivedDelivery(command));

        assertThat(latest(SHIPMENT).cancelReason()).isEqualTo(DeliveryCancelReason.RETURNED);
        assertThat(relations(later)).containsExactly(tuple(earlier, later, DeliveryRelationType.RETURN));
        assertThat(relations(earlier)).isEqualTo(relations(later));
    }

    @Test
    void shouldKeepPreviousDeliveryWhenRelationCannotBeSaved() {
        final DeliveryId earlier = create(SHIPMENT);
        final DeliveryRelationRepository failing = mock(DeliveryRelationRepository.class);
        doThrow(new IllegalStateException("relation")).when(failing).save(any());
        final DeliveryFinder finder = new DeliveryFinder(deliveryRepository);
        final DeliveryPort port = new DeliveryPortImpl(new DeliveryFactory(Clock.systemUTC()), finder,
                new DeliveryChangeService(finder, deliveryRepository, mock(DomainEventPublisher.class)),
                new DeliveryRelationService(failing));

        assertThatThrownBy(() -> transactionTemplate.executeWithoutResult(status -> port.createDerivedDelivery(
                new DeriveDeliveryCommand(DeliveryTarget.shipment(new ShipmentId(43L)), SHIPMENT,
                        DeliveryDerivationType.RETURN, ORIGIN, false, USER_ID, at(10))))).isInstanceOf(IllegalStateException.class);

        assertThat(latest(SHIPMENT).deliveryId()).isEqualTo(earlier);
        assertThat(latest(SHIPMENT).status()).isEqualTo(DeliveryStatus.CREATED);
    }

    private static DeliveryChangedIntegrationEvent translate(final DeliveryIntegrationEventTranslator translator,
                                                             final DeliveryChanged event) {
        return switch (event) {
            case final DeliveryCreated created -> translator.translate(created);
            case final DeliveryAccepted accepted -> translator.translate(accepted);
            case final DeliveryModified modified -> translator.translate(modified);
            case final DeliveryAttemptRecorded attemptRecorded -> translator.translate(attemptRecorded);
            case final DeliveryCompleted completed -> translator.translate(completed);
            case final DeliveryCanceled canceled -> translator.translate(canceled);
            default -> throw new IllegalArgumentException("Unknown delivery event " + event);
        };
    }

    private static List<Tuple> relations(final DeliveryId deliveryId) {
        return inTransaction(() -> deliveryPort.findRelations(deliveryId)).stream()
                .map(relation -> tuple(relation.earlierDeliveryId(), relation.laterDeliveryId(), relation.type()))
                .toList();
    }

    private static DeliveryId create(final DeliveryTarget target) {
        return inTransaction(() -> deliveryPort.createDelivery(command(target, PickupMethod.COURIER,
                DeliveryMethod.COURIER, false)));
    }

    private static void assertFound(final DeliveryReadFilter filter, final DeliveryId expected) {
        assertThat(search(filter, 0, 10).items()).extracting(DeliveryReadItem::deliveryId).containsExactly(expected);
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

    private static DeliverySnapshot latest(final DeliveryTarget target) {
        return inTransaction(() -> deliveryRepository.findByTarget(target).getFirst().snapshot());
    }

    private static Set<String> targetsWithCurrentDelivery() {
        return inTransaction(() -> deliveryRepository.findTargetIdsWithCurrentDelivery(SHIPMENT.type(),
                Set.of(SHIPMENT.id())));
    }

    private static <T> T inTransaction(final Supplier<T> action) {
        return transactionTemplate.execute(status -> action.get());
    }
}
