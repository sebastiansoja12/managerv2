package com.warehouse.returning;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.groups.Tuple.tuple;

import java.util.Arrays;
import java.util.List;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.context.TestConstructor;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

import com.warehouse.eventoutbox.outbox.infrastructure.adapter.secondary.OutboxEventJpaRepository;
import com.warehouse.returning.application.port.primary.ReturnPort;
import com.warehouse.returning.application.service.ReturnProcessingFixture;
import com.warehouse.returning.domain.enumeration.ReasonCode;
import com.warehouse.returning.domain.exception.ReturnTokenIssuanceException;
import com.warehouse.returning.domain.model.ReturnPackageRequest;
import com.warehouse.returning.domain.model.ReturnRequest;
import com.warehouse.returning.domain.model.ReturnStatus;
import com.warehouse.returning.domain.port.secondary.ReturnRepository;
import com.warehouse.returning.domain.vo.DepartmentId;
import com.warehouse.returning.domain.vo.OperatorId;
import com.warehouse.returning.domain.vo.ProcessReturn;
import com.warehouse.returning.domain.vo.ReturnPackageId;
import com.warehouse.returning.domain.vo.ReturnResponse;
import com.warehouse.returning.domain.vo.ReturnToken;
import com.warehouse.returning.domain.vo.ShipmentId;
import com.warehouse.returning.domain.vo.UserId;
import com.warehouse.returning.infrastructure.adapter.secondary.ReturnReadRepository;

@SpringBootTest(classes = ReturnPersistenceTestConfiguration.class, properties = {
        "spring.liquibase.enabled=false", "spring.sql.init.mode=never",
        "manager.events.outbox.enabled=true", "manager.events.outbox.relay.enabled=false",
        "returning.test.return-token-stub=false",
        "returning.resilience.retry.max-attempts=2",
        "returning.resilience.retry.initial-wait=PT0.01S",
        "returning.resilience.circuit-breaker.sliding-window-size=100",
        "returning.resilience.circuit-breaker.minimum-number-of-calls=100"})
@TestConstructor(autowireMode = TestConstructor.AutowireMode.ALL)
class ReturnTokenIssuanceIntegrationTest {

    private static final FakeDeliveryProtection DELIVERY_PROTECTION = FakeDeliveryProtection.start();
    private static final OperatorId OPERATOR = new OperatorId(7L);
    private static final ShipmentId FIRST_SHIPMENT = new ShipmentId(9101L);
    private static final ShipmentId SECOND_SHIPMENT = new ShipmentId(9102L);
    private static final ShipmentId FIRST_RETURN_SHIPMENT = new ShipmentId(10101L);
    private static final String ISSUANCES = "issuances";
    private static final String REVOCATIONS = "revocations";
    private static final String REDEEM = "redeem";

    private final ReturnPort returnPort;
    private final ReturnRepository returns;
    private final ReturnReadRepository returnEntities;
    private final OutboxEventJpaRepository outbox;
    private final JdbcTemplate jdbc;
    private final TransactionTemplate transactions;

    ReturnTokenIssuanceIntegrationTest(final ReturnPort returnPort, final ReturnRepository returns,
                                       final ReturnReadRepository returnEntities,
                                       final OutboxEventJpaRepository outbox, final JdbcTemplate jdbc,
                                       final PlatformTransactionManager transactionManager) {
        this.returnPort = returnPort;
        this.returns = returns;
        this.returnEntities = returnEntities;
        this.outbox = outbox;
        this.jdbc = jdbc;
        this.transactions = new TransactionTemplate(transactionManager);
    }

    @DynamicPropertySource
    static void deliveryProtection(final DynamicPropertyRegistry registry) {
        registry.add("deliveryprotection.url", DELIVERY_PROTECTION::url);
    }

    @AfterAll
    static void stopDeliveryProtection() {
        DELIVERY_PROTECTION.stop();
    }

    @BeforeEach
    void setUp() {
        DELIVERY_PROTECTION.reset();
        returnEntities.deleteAll();
        outbox.deleteAll();
        AuthenticatedCaller.authenticate(new OperatorId(7L));
    }

    @AfterEach
    void tearDown() {
        AuthenticatedCaller.clear();
    }

    @Test
    void shouldRegisterReturnWithCodeIssuedByDeliveryProtection() {
        DELIVERY_PROTECTION.respond(ISSUANCES, 200, issuedTokens(FIRST_RETURN_SHIPMENT));

        final ReturnResponse response = returnPort.process(request(FIRST_SHIPMENT));

        assertThat(response.processReturn())
                .extracting(ProcessReturn::shipmentId, ProcessReturn::returnToken)
                .containsExactly(tuple(FIRST_SHIPMENT, new ReturnToken("654321")));
        assertThat(returnEntities.count()).isEqualTo(1L);
        assertThat(returns.findByShipmentId(FIRST_SHIPMENT).getReturnToken()).isEqualTo(new ReturnToken("654321"));
        assertThat(outboxCount("return.read-model.changed")).isEqualTo(1L);
        assertThat(DELIVERY_PROTECTION.requests(ISSUANCES)).hasSize(1);
        final FakeDeliveryProtection.RecordedRequest issuance = DELIVERY_PROTECTION.requests(ISSUANCES).getFirst();
        assertThat(issuance.authorization()).isEqualTo("Bearer caller-token");
        assertThat(issuance.body()).contains("\"shipmentId\":{\"value\":10101}", "\"departmentId\":{\"value\":3}");
        assertThat(DELIVERY_PROTECTION.requests(REVOCATIONS)).isEmpty();
    }

    @Test
    void shouldRetryIssuanceAfterTransientFailure() {
        DELIVERY_PROTECTION.respond(ISSUANCES, 503, "")
                .respond(ISSUANCES, 200, issuedTokens(FIRST_RETURN_SHIPMENT));

        returnPort.process(request(FIRST_SHIPMENT));

        assertThat(DELIVERY_PROTECTION.requests(ISSUANCES)).hasSize(2);
        assertThat(returnEntities.count()).isEqualTo(1L);
        assertThat(DELIVERY_PROTECTION.requests(REVOCATIONS)).isEmpty();
    }

    @Test
    void shouldNotRetryIssuanceRejectedByDeliveryProtection() {
        DELIVERY_PROTECTION.respond(ISSUANCES, 400, "")
                .respond(REVOCATIONS, 204, "");
        final ReturnRequest request = request(FIRST_SHIPMENT);

        assertThatThrownBy(() -> returnPort.process(request)).isInstanceOf(ReturnTokenIssuanceException.class);

        assertThat(DELIVERY_PROTECTION.requests(ISSUANCES)).hasSize(1);
        assertThat(returnEntities.count()).isZero();
    }

    @Test
    void shouldRollBackAndRevokeCodesWhenNotEveryReturnGotOne() {
        DELIVERY_PROTECTION.respond(ISSUANCES, 200, issuedTokens(FIRST_RETURN_SHIPMENT))
                .respond(REVOCATIONS, 204, "");
        final ReturnRequest request = request(FIRST_SHIPMENT, SECOND_SHIPMENT);

        assertThatThrownBy(() -> returnPort.process(request)).isInstanceOf(ReturnTokenIssuanceException.class);

        assertThat(returnEntities.count()).isZero();
        assertThat(outbox.count()).isZero();
        assertThat(DELIVERY_PROTECTION.requests(REVOCATIONS)).hasSize(1);
        assertThat(DELIVERY_PROTECTION.requests(REVOCATIONS).getFirst().body())
                .isEqualTo("{\"shipmentIds\":[{\"value\":10101},{\"value\":10102}]}");
    }

    @Test
    void shouldRollBackAndRevokeCodesWhenReturnsCannotBePersisted() {
        DELIVERY_PROTECTION.respond(ISSUANCES, 200, issuedTokens(FIRST_RETURN_SHIPMENT))
                .respond(REVOCATIONS, 204, "");
        final ReturnRequest request = request(FIRST_SHIPMENT);
        jdbc.execute("ALTER TABLE integration_event_outbox ADD CONSTRAINT reject_registration CHECK (attempt_count < 0)");
        try {
            assertThatThrownBy(() -> returnPort.process(request)).isInstanceOf(RuntimeException.class);

            assertThat(returnEntities.count()).isZero();
            assertThat(outbox.count()).isZero();
            assertThat(DELIVERY_PROTECTION.requests(REVOCATIONS)).hasSize(1);
            assertThat(DELIVERY_PROTECTION.requests(REVOCATIONS).getFirst().body()).contains("{\"value\":10101}");
        } finally {
            jdbc.execute("ALTER TABLE integration_event_outbox DROP CONSTRAINT reject_registration");
        }
    }

    @Test
    void shouldKeepIssuanceFailureWhenCompensationAlsoFails() {
        DELIVERY_PROTECTION.respond(ISSUANCES, 503, "")
                .respond(ISSUANCES, 503, "")
                .respond(REVOCATIONS, 503, "")
                .respond(REVOCATIONS, 503, "");
        final ReturnRequest request = request(FIRST_SHIPMENT);

        assertThatThrownBy(() -> returnPort.process(request))
                .isInstanceOf(ReturnTokenIssuanceException.class)
                .satisfies(failure -> assertThat(failure.getSuppressed()).hasSize(1));

        assertThat(returnEntities.count()).isZero();
        assertThat(DELIVERY_PROTECTION.requests(ISSUANCES)).hasSize(2);
        assertThat(DELIVERY_PROTECTION.requests(REVOCATIONS)).hasSize(2);
    }

    @Test
    void shouldValidateCodeRedeemedByDeliveryProtection() {
        DELIVERY_PROTECTION.respond(REDEEM, 200, "");

        assertThat(returnPort.validateReturnToken(null, FIRST_SHIPMENT, new ReturnToken("654321")).valid()).isTrue();
        assertThat(DELIVERY_PROTECTION.requests(REDEEM).getFirst().body())
                .isEqualTo("{\"shipmentId\":{\"value\":9101},\"token\":\"654321\"}");
    }

    @Test
    void shouldRejectCodeRefusedByDeliveryProtectionWithoutRetrying() {
        DELIVERY_PROTECTION.respond(REDEEM, 409, "");

        assertThat(returnPort.validateReturnToken(null, FIRST_SHIPMENT, new ReturnToken("000000")).valid()).isFalse();
        assertThat(DELIVERY_PROTECTION.requests(REDEEM)).hasSize(1);
    }

    @Test
    void shouldStartProcessingOnceWhenReturnIsAuthorized() {
        transactions.executeWithoutResult(status ->
                returns.createOrUpdate(ReturnProcessingFixture.returning(ReturnStatus.CREATED)));
        final ShipmentId shipmentId = ReturnProcessingFixture.RETURN_SHIPMENT_ID;

        returnPort.authorize(shipmentId, OPERATOR);
        returnPort.authorize(shipmentId, OPERATOR);

        assertThat(returns.findDetailsById(new ReturnPackageId(123L)).getReturnStatus())
                .isEqualTo(ReturnStatus.PROCESSING);
        assertThat(outboxCount("return.processing.started")).isEqualTo(1L);
    }

    @Test
    void shouldIgnoreAuthorizationOfReturnOwnedByAnotherOperator() {
        transactions.executeWithoutResult(status ->
                returns.createOrUpdate(ReturnProcessingFixture.returning(ReturnStatus.CREATED)));

        returnPort.authorize(ReturnProcessingFixture.RETURN_SHIPMENT_ID, new OperatorId(99L));

        assertThat(returns.findDetailsById(new ReturnPackageId(123L)).getReturnStatus())
                .isEqualTo(ReturnStatus.CREATED);
        assertThat(outboxCount("return.processing.started")).isZero();
    }

    private Long outboxCount(final String eventType) {
        return jdbc.queryForObject("SELECT COUNT(*) FROM integration_event_outbox WHERE event_type = ?", Long.class,
                eventType);
    }

    private String issuedTokens(final ShipmentId shipmentId) {
        return "{\"tokens\":[{\"token\":\"654321\",\"shipmentId\":{\"value\":" + shipmentId.value()
                + "},\"expiresAt\":\"2026-12-10T10:00:00Z\"}]}";
    }

    private ReturnRequest request(final ShipmentId... shipmentIds) {
        final List<ReturnPackageRequest> requests = Arrays.stream(shipmentIds)
                .map(shipmentId -> new ReturnPackageRequest(new DepartmentId(3L), "Damaged parcel", shipmentId,
                        new ShipmentId(shipmentId.value() + 1000L), new UserId(11L), ReasonCode.DAMAGED))
                .toList();
        return new ReturnRequest(new DepartmentId(1L), new UserId(2L), OPERATOR, requests);
    }
}
