package com.warehouse.delivery.infrastructure.adapter.primary.kafka;

import com.warehouse.delivery.api.event.DeliveryTargetReturnCanceledIntegrationEvent;
import static com.warehouse.delivery.domain.model.DeliveryFixture.COURIER;
import static com.warehouse.delivery.domain.model.DeliveryFixture.DESTINATION;
import static com.warehouse.delivery.domain.model.DeliveryFixture.ORIGIN;
import static com.warehouse.delivery.domain.model.DeliveryFixture.OTHER_COURIER;
import static com.warehouse.delivery.domain.model.DeliveryFixture.REQUESTED_AT;
import static com.warehouse.delivery.domain.model.DeliveryFixture.USER_ID;
import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.BooleanSupplier;
import java.util.function.Predicate;

import javax.sql.DataSource;

import org.apache.kafka.clients.consumer.ConsumerConfig;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.apache.kafka.clients.consumer.KafkaConsumer;
import org.apache.kafka.common.serialization.StringDeserializer;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.SpringBootConfiguration;
import org.springframework.boot.autoconfigure.ImportAutoConfiguration;
import org.springframework.boot.data.jpa.autoconfigure.DataJpaRepositoriesAutoConfiguration;
import org.springframework.boot.hibernate.autoconfigure.HibernateJpaAutoConfiguration;
import org.springframework.boot.jackson.autoconfigure.JacksonAutoConfiguration;
import org.springframework.boot.jdbc.DataSourceBuilder;
import org.springframework.boot.jdbc.autoconfigure.JdbcTemplateAutoConfiguration;
import org.springframework.boot.kafka.autoconfigure.KafkaAutoConfiguration;
import org.springframework.boot.persistence.autoconfigure.EntityScan;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.transaction.autoconfigure.TransactionAutoConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.kafka.test.EmbeddedKafkaBroker;
import org.springframework.kafka.test.context.EmbeddedKafka;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.transaction.support.TransactionTemplate;

import com.warehouse.commonassets.context.TenantContext;
import com.warehouse.commonassets.enumeration.HandoverPlace;
import com.warehouse.commonassets.enumeration.delivery.DeliveryCancelReason;
import com.warehouse.commonassets.enumeration.delivery.DeliveryDerivationType;
import com.warehouse.commonassets.enumeration.delivery.DeliveryMethod;
import com.warehouse.commonassets.enumeration.delivery.DeliveryStatus;
import com.warehouse.commonassets.enumeration.delivery.DeliveryStepStatus;
import com.warehouse.commonassets.enumeration.delivery.DeliveryTargetType;
import com.warehouse.commonassets.enumeration.delivery.PickupMethod;
import com.warehouse.commonassets.event.integration.context.TenantIntegrationEventContext;
import com.warehouse.commonassets.identificator.DepartmentId;
import com.warehouse.commonassets.identificator.TenantId;
import com.warehouse.commonassets.identificator.UserId;
import com.warehouse.commonassets.kafka.infrastructure.config.KafkaConfiguration;
import com.warehouse.commonassets.model.UsernameTenantPasswordAuthenticationToken;
import com.warehouse.commonassets.repository.TenantContextProvider;
import com.warehouse.commonassets.repository.TenantDetails;
import com.warehouse.delivery.api.dto.DeliveryHandoverReceiptDto;
import com.warehouse.delivery.api.dto.DeliveryRouteDto;
import com.warehouse.delivery.api.dto.DeliveryTargetDto;
import com.warehouse.delivery.api.event.DeliveryTargetAcceptedIntegrationEvent;
import com.warehouse.delivery.api.event.DeliveryTargetCollectedIntegrationEvent;
import com.warehouse.delivery.api.event.DeliveryTargetDeliveredIntegrationEvent;
import com.warehouse.delivery.api.event.DeliveryTargetDepartmentsChangedIntegrationEvent;
import com.warehouse.delivery.api.event.DeliveryTargetDerivedIntegrationEvent;
import com.warehouse.delivery.api.event.DeliveryTargetDestinationChangedIntegrationEvent;
import com.warehouse.delivery.api.event.DeliveryTargetIntegrationEvent;
import com.warehouse.delivery.api.event.DeliveryTargetRegisteredIntegrationEvent;
import com.warehouse.delivery.api.event.DeliveryTargetSentOutIntegrationEvent;
import com.warehouse.delivery.api.event.DeliveryTargetWithdrawnIntegrationEvent;
import com.warehouse.delivery.api.event.DeliveryTargetsConsolidatedIntegrationEvent;
import com.warehouse.delivery.api.event.DeliveryTargetsConsolidationRevertedIntegrationEvent;
import com.warehouse.delivery.api.event.DeliveryTargetsUnloadedIntegrationEvent;
import com.warehouse.delivery.api.event.DeliveryTopics;
import com.warehouse.delivery.application.listener.DeliveryAuditLogTranslator;
import com.warehouse.delivery.application.listener.DeliveryIntegrationEventTranslator;
import com.warehouse.delivery.application.service.DeliveryFinder;
import com.warehouse.delivery.configuration.DeliveryConfiguration;
import com.warehouse.delivery.domain.model.Delivery;
import com.warehouse.delivery.domain.vo.DeliverySnapshot;
import com.warehouse.delivery.domain.vo.DeliveryStepSnapshot;
import com.warehouse.delivery.domain.vo.DeliveryTarget;
import com.warehouse.delivery.domain.vo.HandoverReceipt;
import com.warehouse.delivery.infrastructure.adapter.secondary.DeliverySignatureReadRepository;
import com.warehouse.delivery.infrastructure.adapter.secondary.entity.DeliveryEntity;
import com.warehouse.eventoutbox.application.port.secondary.IntegrationEventPublisher;
import com.warehouse.eventoutbox.configuration.EventOutboxConfiguration;
import com.warehouse.eventoutbox.infrastructure.adapter.secondary.SpringDomainEventPublisher;
import com.warehouse.eventoutbox.outbox.infrastructure.adapter.secondary.OutboxEventJpaRepository;
import com.warehouse.eventoutbox.outbox.infrastructure.adapter.secondary.entity.OutboxEventEntity;

import io.zonky.test.db.postgres.embedded.EmbeddedPostgres;
import liquibase.Contexts;
import liquibase.LabelExpression;
import liquibase.Liquibase;
import liquibase.database.jvm.JdbcConnection;
import liquibase.exception.LiquibaseException;
import liquibase.resource.DirectoryResourceAccessor;

@EmbeddedKafka
@DirtiesContext
@SpringBootTest(classes = DeliveryTargetKafkaIntegrationTest.TestApplication.class,
        webEnvironment = SpringBootTest.WebEnvironment.NONE, properties = {
        "spring.application.name=delivery-request-test",
        "spring.jackson.use-jackson2-defaults=true",
        "spring.jpa.hibernate.ddl-auto=none",
        "spring.kafka.consumer.auto-offset-reset=earliest",
        "manager.events.topics.provision=true",
        "manager.events.outbox.enabled=true",
        "manager.events.outbox.relay.enabled=true",
        "manager.events.outbox.relay.poll-interval=1s",
        "manager.events.consumer.retry.max-attempts=4",
        "manager.events.consumer.retry.initial-delay=1s",
        "manager.events.consumer.retry.multiplier=1",
        "manager.events.consumer.retry.max-delay=1s"
})
class DeliveryTargetKafkaIntegrationTest {

    private static final Path CHANGELOG_ROOT = Path.of("../../Application/src/main/resources");
    private static final Duration TIMEOUT = Duration.ofSeconds(40);
    private static final TenantId TENANT = new TenantId(1L);
    private static final TenantId OTHER_TENANT = new TenantId(2L);
    private static final DepartmentId OTHER_DEPARTMENT = new DepartmentId(8L);

    @Autowired
    private EmbeddedKafkaBroker embeddedKafkaBroker;

    @Autowired
    private IntegrationEventPublisher integrationEventPublisher;

    @Autowired
    private TransactionTemplate transactionTemplate;

    @Autowired
    private TenantContext tenantContext;

    @Autowired
    private DeliveryFinder deliveryFinder;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Test
    void shouldCreateDeliveryWithReadModelHistoryAndPublishedEvents() {
        final DeliveryTargetDto shipment = shipment("101");

        request(creation(shipment, 0));

        final DeliverySnapshot delivery = await(shipment, created -> true);
        assertThat(delivery.status()).isEqualTo(DeliveryStatus.CREATED);
        assertThat(delivery.origin().departmentId()).isEqualTo(ORIGIN);
        assertThat(delivery.destination().departmentId()).isEqualTo(DESTINATION);
        assertThat(delivery.steps().getFirst().userId()).isEqualTo(USER_ID);
        await(() -> publishedFor(delivery) >= 1);
        await(() -> "CREATED".equals(readModelStatus(shipment)));

        request(new DeliveryTargetAcceptedIntegrationEvent(shipment, null, null, at(1)));
        await(() -> "IN_PROGRESS".equals(readModelStatus(shipment)));
        assertThat(count("deliveries_rd", shipment)).isEqualTo(1);
        await(() -> List.of("CREATED:" + USER_ID.value(), "MODIFIED:" + USER_ID.value())
                .equals(history(delivery)));
    }

    @Test
    void shouldHandleEveryKindOfRequest() {
        final DeliveryTargetDto shipment = shipment("201");
        final DeliveryTargetDto source = shipment("204");
        final DeliveryTargetDto returned = shipment("202");
        final DeliveryTargetDto canceled = shipment("203");
        final DeliveryTargetDto pallet = pallet("PAL-201");
        final DeliveryTargetDto revertedPallet = pallet("PAL-202");

        request(creation(shipment, 0));
        request(new DeliveryTargetDestinationChangedIntegrationEvent(shipment, OTHER_DEPARTMENT, at(1)));
        await(shipment, delivery -> OTHER_DEPARTMENT.equals(delivery.destination().departmentId()));
        request(creation(source, 0));
        request(new DeliveryTargetDerivedIntegrationEvent(returned, source, DeliveryDerivationType.RETURN,
                false, at(2)));
        await(returned, delivery -> true);
        request(creation(canceled, 0));
        request(new DeliveryTargetWithdrawnIntegrationEvent(canceled, DeliveryCancelReason.SHIPMENT_WITHDRAWN,
                at(3)));
        await(canceled, delivery -> delivery.status() == DeliveryStatus.CANCELED);
        request(consolidation(revertedPallet, shipment, 4));
        request(new DeliveryTargetsConsolidationRevertedIntegrationEvent(revertedPallet,
                DeliveryCancelReason.PALLET_LOADING_REVERTED, List.of(shipment), at(5)));
        await(revertedPallet, delivery -> delivery.status() == DeliveryStatus.CANCELED);
        request(consolidation(pallet, shipment, 6));
        request(consolidation(pallet, shipment, 6));
        request(consolidation(pallet, shipment, 7));
        request(new DeliveryTargetDepartmentsChangedIntegrationEvent(pallet, ORIGIN, OTHER_DEPARTMENT, at(8)));
        request(new DeliveryTargetsUnloadedIntegrationEvent(pallet, OTHER_DEPARTMENT,
                List.of(shipment), null, null, at(9)));

        final DeliverySnapshot palletDelivery = await(pallet, delivery -> delivery.status() == DeliveryStatus.CLOSED);
        final DeliverySnapshot shipmentDelivery = latest(shipment).orElseThrow();
        assertThat(palletDelivery.destination().departmentId()).isEqualTo(OTHER_DEPARTMENT);
        assertThat(latest(revertedPallet).orElseThrow().cancelReason())
                .isEqualTo(DeliveryCancelReason.PALLET_LOADING_REVERTED);
        assertThat(shipmentDelivery.destination().departmentId()).isEqualTo(OTHER_DEPARTMENT);
        assertThat(shipmentDelivery.currentDepartmentId()).isEqualTo(OTHER_DEPARTMENT);
        assertThat(count("deliveries", shipment)).isEqualTo(3);
        assertThat(relationsFrom(shipment)).containsExactlyInAnyOrder("CONSOLIDATION", "CONTINUATION",
                "CONSOLIDATION", "CONTINUATION");
        assertThat(relationsFrom(source)).containsExactly("RETURN");
        assertThat(latest(returned).orElseThrow().origin().departmentId()).isEqualTo(ORIGIN);
        assertThat(latest(source).orElseThrow().cancelReason()).isEqualTo(DeliveryCancelReason.RETURNED);
        assertThat(latest(canceled).orElseThrow().cancelReason()).isEqualTo(DeliveryCancelReason.SHIPMENT_WITHDRAWN);
    }

    @Test
    void shouldResumeDeliveryWhenReturnIsCanceled() {
        final DeliveryTargetDto source = shipment("251");
        final DeliveryTargetDto returned = shipment("252");
        request(creation(source, 0));
        request(new DeliveryTargetAcceptedIntegrationEvent(source, null, null, at(1)));
        await(source, delivery -> delivery.status() == DeliveryStatus.IN_PROGRESS);
        request(new DeliveryTargetDerivedIntegrationEvent(returned, source, DeliveryDerivationType.RETURN,
                false, at(2)));
        await(source, delivery -> delivery.cancelReason() == DeliveryCancelReason.RETURNED);

        request(new DeliveryTargetWithdrawnIntegrationEvent(returned, DeliveryCancelReason.SHIPMENT_WITHDRAWN,
                at(3)));
        request(new DeliveryTargetReturnCanceledIntegrationEvent(source, at(4)));
        request(new DeliveryTargetReturnCanceledIntegrationEvent(source, at(4)));

        await(source, delivery -> delivery.status() == DeliveryStatus.IN_PROGRESS);
        await(returned, delivery -> delivery.status() == DeliveryStatus.CANCELED);
        assertThat(count("deliveries", source)).isEqualTo(2);
        assertThat(relationsFrom(source)).containsExactlyInAnyOrder("RETURN", "CONTINUATION");
    }

    @Test
    void shouldIgnoreRepeatedRequest() {
        final DeliveryTargetDto shipment = shipment("301");

        request(creation(shipment, 0));
        request(creation(shipment, 0));
        request(new DeliveryTargetDestinationChangedIntegrationEvent(shipment, OTHER_DEPARTMENT, at(1)));

        await(shipment, delivery -> OTHER_DEPARTMENT.equals(delivery.destination().departmentId()));
        assertThat(count("deliveries", shipment)).isEqualTo(1);
    }

    @Test
    void shouldRecordWhichCourierBroughtShipmentAndPalletOnce() {
        final DeliveryTargetDto shipment = shipment("351");
        final DeliveryTargetDto loaded = shipment("352");
        final DeliveryTargetDto pallet = pallet("PAL-351");
        request(creation(shipment, 0));
        request(creation(loaded, 0));
        request(new DeliveryTargetAcceptedIntegrationEvent(shipment, COURIER.supplierId(), COURIER.vehicleId(),
                at(1)));
        request(new DeliveryTargetAcceptedIntegrationEvent(shipment, COURIER.supplierId(), COURIER.vehicleId(),
                at(1)));
        request(new DeliveryTargetAcceptedIntegrationEvent(shipment, OTHER_COURIER.supplierId(),
                OTHER_COURIER.vehicleId(), at(2)));
        request(consolidation(pallet, loaded, 3));
        request(new DeliveryTargetsUnloadedIntegrationEvent(pallet, DESTINATION, List.of(loaded),
                OTHER_COURIER.supplierId(), OTHER_COURIER.vehicleId(), at(4)));
        request(new DeliveryTargetDestinationChangedIntegrationEvent(shipment, OTHER_DEPARTMENT, at(5)));

        await(shipment, delivery -> OTHER_DEPARTMENT.equals(delivery.destination().departmentId()));
        await(pallet, delivery -> delivery.status() == DeliveryStatus.CLOSED);

        assertThat(intakes(shipment)).containsExactly("SHIPMENT:11:21:1");
        assertThat(intakes(pallet)).containsExactly("PALLET:12:22:2");
        assertThat(intakes(loaded)).isEmpty();
    }

    @Test
    void shouldRetryUnloadingUntilLoadingArrives() {
        final DeliveryTargetDto shipment = shipment("401");
        final DeliveryTargetDto pallet = pallet("PAL-401");
        request(creation(shipment, 0));
        await(shipment, delivery -> true);

        request(new DeliveryTargetsUnloadedIntegrationEvent(pallet, DESTINATION, List.of(shipment),
                null, null, at(2)));
        assertThat(record(DeliveryTopics.TARGETS + ".delivery.retry-0", pallet).value()).contains("PAL-401");
        assertThat(latest(pallet)).isEmpty();
        request(consolidation(pallet, shipment, 1));

        await(pallet, delivery -> delivery.status() == DeliveryStatus.CLOSED);
        final DeliverySnapshot resumed = latest(shipment).orElseThrow();
        assertThat(resumed.status()).isNotEqualTo(DeliveryStatus.CANCELED);
        assertThat(resumed.currentDepartmentId()).isEqualTo(DESTINATION);
    }

    @Test
    void shouldMoveUnloadingWithoutLoadingToDeadLetterTopic() {
        final DeliveryTargetDto pallet = pallet("PAL-501");

        request(new DeliveryTargetsUnloadedIntegrationEvent(pallet, DESTINATION, List.of(), null, null,
                at(1)));

        assertThat(record(DeliveryTopics.TARGETS + ".delivery.dlt", pallet).value()).contains("PAL-501");
        assertThat(latest(pallet)).isEmpty();
    }

    @Test
    void shouldNotCancelDeliveryOfAnotherTenant() {
        final DeliveryTargetDto shipment = shipment("601");
        request(creation(shipment, 0));
        await(shipment, delivery -> true);

        request(OTHER_TENANT, new DeliveryTargetWithdrawnIntegrationEvent(shipment,
                DeliveryCancelReason.SHIPMENT_WITHDRAWN, at(1)));

        assertThat(record(DeliveryTopics.TARGETS + ".delivery.dlt", shipment).value()).contains("601");
        assertThat(latest(shipment).orElseThrow().status()).isEqualTo(DeliveryStatus.CREATED);
    }

    @Test
    void shouldCloseDeliveryAfterEveryRequestedStep() {
        final DeliveryTargetDto shipment = shipment("701");
        request(creation(shipment, 0));
        request(new DeliveryTargetCollectedIntegrationEvent(shipment, COURIER.supplierId(), COURIER.vehicleId(),
                at(1)));
        request(new DeliveryTargetAcceptedIntegrationEvent(shipment, null, null, at(2)));
        request(new DeliveryTargetSentOutIntegrationEvent(shipment, at(3)));

        request(new DeliveryTargetDeliveredIntegrationEvent(shipment, null,
                new DeliveryHandoverReceiptDto(HandoverPlace.NEIGHBOUR, "Jan", null), at(4)));

        final DeliverySnapshot delivery = await(shipment, closed -> closed.status() == DeliveryStatus.CLOSED);
        assertThat(delivery.steps()).extracting(DeliveryStepSnapshot::status).containsExactly(
                DeliveryStepStatus.CREATED, DeliveryStepStatus.COLLECTED, DeliveryStepStatus.ACCEPTED,
                DeliveryStepStatus.OUT_FOR_DELIVERY, DeliveryStepStatus.DELIVERED);
        assertThat(delivery.carrier()).isEqualTo(COURIER);
        assertThat(delivery.steps().get(2).location().departmentId()).isEqualTo(ORIGIN);
        assertThat(delivery.steps().getLast().handoverReceipt())
                .isEqualTo(new HandoverReceipt(HandoverPlace.NEIGHBOUR, "Jan", null));
    }

    private void request(final DeliveryTargetIntegrationEvent request) {
        request(TENANT, request);
    }

    private void request(final TenantId tenantId, final DeliveryTargetIntegrationEvent request) {
        this.tenantContext.runAs(tenantId, USER_ID, ORIGIN, () -> this.transactionTemplate.executeWithoutResult(
                status -> this.integrationEventPublisher.publish(request)));
    }

    private Optional<DeliverySnapshot> latest(final DeliveryTargetDto target) {
        return this.tenantContext.runAs(TENANT, USER_ID, ORIGIN, () -> this.transactionTemplate.execute(
                status -> this.deliveryFinder.findLatest(new DeliveryTarget(target.type(), target.id()))
                        .map(Delivery::snapshot)));
    }

    private DeliverySnapshot await(final DeliveryTargetDto target, final Predicate<DeliverySnapshot> condition) {
        await(() -> latest(target).filter(condition).isPresent());
        return latest(target).orElseThrow();
    }

    private static void await(final BooleanSupplier condition) {
        final long deadline = System.nanoTime() + TIMEOUT.toNanos();
        while (!condition.getAsBoolean()) {
            assertThat(System.nanoTime()).as("Condition not met within " + TIMEOUT).isLessThan(deadline);
            try {
                Thread.sleep(200);
            } catch (final InterruptedException exception) {
                Thread.currentThread().interrupt();
                throw new IllegalStateException(exception);
            }
        }
    }

    private int count(final String table, final DeliveryTargetDto target) {
        return this.jdbcTemplate.queryForObject("SELECT COUNT(*) FROM " + table + " WHERE target_id = ?",
                Integer.class, target.id());
    }

    private List<String> history(final DeliverySnapshot delivery) {
        return this.jdbcTemplate.queryForList("SELECT event_type || ':' || user_id FROM deliveries_history "
                        + "WHERE delivery_id = ? AND tenant_id = ? ORDER BY occurred_at",
                String.class, delivery.deliveryId().getId(), TENANT.value());
    }

    private String readModelStatus(final DeliveryTargetDto target) {
        return this.jdbcTemplate.queryForList("SELECT status FROM deliveries_rd WHERE target_id = ? AND tenant_id = ?",
                String.class, target.id(), TENANT.value()).stream().findFirst().orElse(null);
    }

    private List<String> relationsFrom(final DeliveryTargetDto target) {
        return this.jdbcTemplate.queryForList("""
                SELECT relation.reason FROM delivery_relation relation
                  JOIN deliveries delivery ON delivery.id = relation.from_delivery_id
                 WHERE delivery.target_id = ?
                """, String.class, target.id());
    }

    private List<String> intakes(final DeliveryTargetDto target) {
        return this.jdbcTemplate.queryForList("""
                SELECT target_type || ':' || supplier_id || ':' || vehicle_id || ':' || department_id
                  FROM courier_intakes
                 WHERE target_id = ? AND tenant_id = ?
                """, String.class, target.id(), TENANT.value());
    }

    private int publishedFor(final DeliverySnapshot delivery) {
        return this.jdbcTemplate.queryForObject("""
                SELECT COUNT(*) FROM integration_event_outbox
                 WHERE topic = ? AND message_key = ? AND status = 'PUBLISHED'
                """, Integer.class, DeliveryTopics.EVENTS, String.valueOf(delivery.deliveryId().getId()));
    }

    private ConsumerRecord<String, String> record(final String topic, final DeliveryTargetDto target) {
        try (KafkaConsumer<String, String> consumer = new KafkaConsumer<>(Map.of(
                ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG, this.embeddedKafkaBroker.getBrokersAsString(),
                ConsumerConfig.GROUP_ID_CONFIG, "reader-" + topic,
                ConsumerConfig.AUTO_OFFSET_RESET_CONFIG, "earliest"),
                new StringDeserializer(), new StringDeserializer())) {
            consumer.subscribe(List.of(topic));
            final long deadline = System.nanoTime() + TIMEOUT.toNanos();
            while (System.nanoTime() < deadline) {
                for (final ConsumerRecord<String, String> record : consumer.poll(Duration.ofMillis(500))) {
                    if (target.id().equals(record.key())) {
                        return record;
                    }
                }
            }
        }
        throw new AssertionError("No record for " + target + " on " + topic);
    }

    private static DeliveryTargetRegisteredIntegrationEvent creation(final DeliveryTargetDto target,
                                                                     final int second) {
        return new DeliveryTargetRegisteredIntegrationEvent(target, route(DeliveryMethod.COURIER), true, at(second));
    }

    private static DeliveryTargetsConsolidatedIntegrationEvent consolidation(final DeliveryTargetDto pallet,
                                                                             final DeliveryTargetDto shipment,
                                                                             final int second) {
        return new DeliveryTargetsConsolidatedIntegrationEvent(pallet, route(DeliveryMethod.DEPARTMENT),
                List.of(shipment), at(second));
    }

    private static DeliveryRouteDto route(final DeliveryMethod method) {
        return new DeliveryRouteDto(ORIGIN, PickupMethod.DEPARTMENT, null, DESTINATION, method, null);
    }

    private static Instant at(final int second) {
        return REQUESTED_AT.plusSeconds(second);
    }

    private static DeliveryTargetDto shipment(final String id) {
        return new DeliveryTargetDto(DeliveryTargetType.SHIPMENT, id);
    }

    private static DeliveryTargetDto pallet(final String id) {
        return new DeliveryTargetDto(DeliveryTargetType.PALLET, id);
    }

    @SpringBootConfiguration
    @EntityScan(basePackageClasses = {DeliveryEntity.class, OutboxEventEntity.class})
    @EnableJpaRepositories(basePackageClasses = {OutboxEventJpaRepository.class,
            DeliverySignatureReadRepository.class})
    @ImportAutoConfiguration({JdbcTemplateAutoConfiguration.class, HibernateJpaAutoConfiguration.class,
            DataJpaRepositoriesAutoConfiguration.class,
            TransactionAutoConfiguration.class, JacksonAutoConfiguration.class, KafkaAutoConfiguration.class})
    @Import({EventOutboxConfiguration.class, KafkaConfiguration.class, TenantContext.class,
            TenantIntegrationEventContext.class, SpringDomainEventPublisher.class, DeliveryConfiguration.class,
            DeliveryIntegrationEventTranslator.class, DeliveryAuditLogTranslator.class})
    static class TestApplication {

        @Bean
        EmbeddedPostgres embeddedPostgres() throws IOException {
            return EmbeddedPostgres.start();
        }

        @Bean
        DataSource dataSource(final EmbeddedPostgres embeddedPostgres)
                throws IOException, SQLException, LiquibaseException {
            try (Connection connection = embeddedPostgres.getPostgresDatabase().getConnection()) {
                new Liquibase("changelog/db.changelog-master.xml", new DirectoryResourceAccessor(CHANGELOG_ROOT),
                        new JdbcConnection(connection)).update(new Contexts(), new LabelExpression());
            }
            return DataSourceBuilder.create().url(embeddedPostgres.getJdbcUrl("postgres", "postgres")).build();
        }

        @Bean
        TenantContextProvider tenantContextProvider() {
            return () -> Optional.ofNullable(SecurityContextHolder.getContext().getAuthentication())
                    .map(UsernameTenantPasswordAuthenticationToken.class::cast)
                    .map(authentication -> new TenantDetails(authentication.getTenantId(),
                            authentication.getPrincipal() instanceof final UserId userId ? userId : null,
                            authentication.getDepartmentId()));
        }
    }
}
