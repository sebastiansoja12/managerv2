package com.warehouse.returntoken;

import static com.warehouse.returntoken.ReturnTokenFixture.DEPARTMENT_ID;
import static com.warehouse.returntoken.ReturnTokenFixture.OPERATOR_ID;
import static com.warehouse.returntoken.ReturnTokenFixture.OTHER_SHIPMENT_ID;
import static com.warehouse.returntoken.ReturnTokenFixture.SHIPMENT_ID;
import static com.warehouse.returntoken.ReturnTokenFixture.USER_ID;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.groups.Tuple.tuple;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.kafka.autoconfigure.KafkaAutoConfiguration;
import org.springframework.boot.persistence.autoconfigure.EntityScan;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.TestConstructor;

import com.warehouse.deliveryprotection.identificator.OperatorId;
import com.warehouse.deliveryprotection.identificator.ShipmentId;
import com.warehouse.eventoutbox.configuration.EventOutboxConfiguration;
import com.warehouse.eventoutbox.outbox.infrastructure.adapter.secondary.OutboxEventJpaRepository;
import com.warehouse.eventoutbox.outbox.infrastructure.adapter.secondary.entity.OutboxEventEntity;
import com.warehouse.returntoken.application.listener.ReturnTokenIntegrationEventTranslator;
import com.warehouse.returntoken.application.port.primary.ReturnTokenPort;
import com.warehouse.returntoken.application.port.primary.command.IssueReturnTokenCommand;
import com.warehouse.returntoken.application.port.primary.command.IssueReturnTokensCommand;
import com.warehouse.returntoken.application.port.primary.command.ReturnTokenCodeCommand;
import com.warehouse.returntoken.application.port.primary.command.RevokeReturnTokensCommand;
import com.warehouse.returntoken.application.port.primary.result.ReturnPackageResponse;
import com.warehouse.returntoken.application.port.secondary.ReturnTokenRepository;
import com.warehouse.returntoken.configuration.ReturnTokenConfiguration;
import com.warehouse.returntoken.domain.enumeration.ReturnTokenStatus;
import com.warehouse.returntoken.domain.enumeration.RevocationReason;
import com.warehouse.returntoken.domain.exception.ReturnTokenRedemptionException;
import com.warehouse.returntoken.domain.model.ReturnToken;
import com.warehouse.returntoken.domain.vo.ReturnTokenCode;
import com.warehouse.returntoken.infrastructure.adapter.secondary.ReturnTokenReadRepository;
import com.warehouse.returntoken.infrastructure.adapter.secondary.entity.ReturnTokenEntity;
import com.warehouse.returntoken.infrastructure.adapter.secondary.event.ReturnTokenIntegrationEventContext;

@SpringBootTest(classes = ReturnTokenIssuanceIntegrationTest.ReturnTokenIntegrationTestConfiguration.class,
        properties = {
                "returntoken.code-secret=integration-test-secret",
                "manager.events.outbox.enabled=true",
                "manager.events.outbox.relay.enabled=false",
                "manager.events.consumer.retry.enabled=false"
        })
@TestConstructor(autowireMode = TestConstructor.AutowireMode.ALL)
class ReturnTokenIssuanceIntegrationTest {

    private final ReturnTokenPort returnTokenPort;
    private final ReturnTokenReadRepository returnTokens;
    private final ReturnTokenRepository returnTokenRepository;
    private final OutboxEventJpaRepository outbox;
    private final JdbcTemplate jdbc;

    ReturnTokenIssuanceIntegrationTest(final ReturnTokenPort returnTokenPort,
                                       final ReturnTokenReadRepository returnTokens,
                                       final ReturnTokenRepository returnTokenRepository,
                                       final OutboxEventJpaRepository outbox, final JdbcTemplate jdbc) {
        this.returnTokenPort = returnTokenPort;
        this.returnTokens = returnTokens;
        this.returnTokenRepository = returnTokenRepository;
        this.outbox = outbox;
        this.jdbc = jdbc;
    }

    @Configuration(proxyBeanMethods = false)
    @EnableAutoConfiguration(exclude = KafkaAutoConfiguration.class)
    @EntityScan(basePackageClasses = {ReturnTokenEntity.class, OutboxEventEntity.class})
    @EnableJpaRepositories(basePackageClasses = {ReturnTokenReadRepository.class, OutboxEventJpaRepository.class})
    @Import({EventOutboxConfiguration.class, ReturnTokenConfiguration.class,
            ReturnTokenIntegrationEventTranslator.class, ReturnTokenIntegrationEventContext.class})
    static class ReturnTokenIntegrationTestConfiguration {
    }

    @BeforeEach
    void setUp() {
        returnTokens.deleteAll();
        outbox.deleteAll();
    }

    @Test
    void shouldIssueAndPersistCodeForEveryReturnInOneTransaction() {
        final List<ReturnPackageResponse> responses = returnTokenPort.issue(issueCommand());

        assertThat(responses).extracting(ReturnPackageResponse::shipmentId)
                .containsExactly(SHIPMENT_ID, OTHER_SHIPMENT_ID);
        assertThat(responses).extracting(response -> response.code().value())
                .allMatch(code -> code.matches("\\d{6}"));
        assertThat(returnTokens.count()).isEqualTo(2L);
        assertThat(activeToken(SHIPMENT_ID).getTokenDigest()).isNotEqualTo(responses.getFirst().code().value());
        assertThat(outboxCount("return-token.issued")).isEqualTo(2L);
        assertThat(jdbc.queryForList("SELECT payload FROM integration_event_outbox", String.class))
                .allMatch(payload -> !payload.contains(responses.getFirst().code().value()));
    }

    @Test
    void shouldIssueNothingWhenOneOfTheCodesCannotBeRecorded() {
        jdbc.execute("ALTER TABLE integration_event_outbox ADD CONSTRAINT reject_issuance CHECK (attempt_count < 0)");
        try {
            final IssueReturnTokensCommand command = issueCommand();

            assertThatThrownBy(() -> returnTokenPort.issue(command)).isInstanceOf(RuntimeException.class);

            assertThat(returnTokens.count()).isZero();
            assertThat(outbox.count()).isZero();
        } finally {
            jdbc.execute("ALTER TABLE integration_event_outbox DROP CONSTRAINT reject_issuance");
        }
    }

    @Test
    void shouldReissueCodeForShipmentThatAlreadyHasActiveCode() {
        jdbc.execute("ALTER TABLE return_tokens ADD COLUMN active_shipment_id BIGINT GENERATED ALWAYS AS "
                + "(CASE WHEN status = 'ISSUED' THEN shipment_id END)");
        jdbc.execute("ALTER TABLE return_tokens ADD CONSTRAINT one_active_code_per_shipment UNIQUE (active_shipment_id)");
        try {
            final ReturnTokenCode previousCode = returnTokenPort.issue(issueCommand()).getFirst().code();

            final ReturnTokenCode reissuedCode = returnTokenPort.issue(issueCommand()).getFirst().code();

            assertThat(returnTokens.count()).isEqualTo(4L);
            assertThat(activeToken(SHIPMENT_ID).getStatus()).isEqualTo(ReturnTokenStatus.ISSUED);
            assertThat(outboxCount("return-token.revoked")).isEqualTo(2L);
            final ReturnTokenCodeCommand staleRedemption = redemption(previousCode);
            assertThatThrownBy(() -> returnTokenPort.redeem(staleRedemption))
                    .isInstanceOf(ReturnTokenRedemptionException.class);
            returnTokenPort.redeem(redemption(reissuedCode));
            assertThat(latestToken(SHIPMENT_ID).getStatus()).isEqualTo(ReturnTokenStatus.CONSUMED);
        } finally {
            jdbc.execute("ALTER TABLE return_tokens DROP CONSTRAINT one_active_code_per_shipment");
            jdbc.execute("ALTER TABLE return_tokens DROP COLUMN active_shipment_id");
        }
    }

    @Test
    void shouldRevokeIssuedCodesAsCompensationOnlyOnce() {
        final List<ReturnPackageResponse> responses = returnTokenPort.issue(issueCommand());
        final RevokeReturnTokensCommand revocation = new RevokeReturnTokensCommand(
                List.of(SHIPMENT_ID, OTHER_SHIPMENT_ID), OPERATOR_ID, USER_ID);

        returnTokenPort.revoke(revocation);
        returnTokenPort.revoke(revocation);

        assertThat(List.of(latestToken(SHIPMENT_ID), latestToken(OTHER_SHIPMENT_ID)))
                .extracting(ReturnToken::getStatus, ReturnToken::getRevocationReason)
                .containsOnly(tuple(ReturnTokenStatus.REVOKED, RevocationReason.COMPENSATED));
        assertThat(outboxCount("return-token.revoked")).isEqualTo(2L);
        final ReturnTokenCodeCommand redemption = redemption(responses.getFirst().code());
        assertThatThrownBy(() -> returnTokenPort.redeem(redemption))
                .isInstanceOf(ReturnTokenRedemptionException.class);
    }

    @Test
    void shouldNotRevokeCodesOfAnotherOperator() {
        returnTokenPort.issue(issueCommand());

        returnTokenPort.revoke(new RevokeReturnTokensCommand(List.of(SHIPMENT_ID), new OperatorId(99L), USER_ID));

        assertThat(activeToken(SHIPMENT_ID).getStatus()).isEqualTo(ReturnTokenStatus.ISSUED);
        assertThat(outboxCount("return-token.revoked")).isZero();
    }

    @Test
    void shouldAuthorizeReturnWhenIssuedCodeIsRedeemed() {
        final ReturnTokenCode code = returnTokenPort.issue(issueCommand()).getFirst().code();

        returnTokenPort.redeem(redemption(code));

        assertThat(latestToken(SHIPMENT_ID).getStatus()).isEqualTo(ReturnTokenStatus.CONSUMED);
        assertThat(outboxCount("return-token.redeemed")).isEqualTo(1L);
        assertThat(outboxCount("return.authorized")).isEqualTo(1L);
        assertThat(jdbc.queryForObject("SELECT topic FROM integration_event_outbox WHERE event_type = ?",
                String.class, "return.authorized")).isEqualTo("return.authorized");
        assertThat(jdbc.queryForObject("SELECT payload FROM integration_event_outbox WHERE event_type = ?",
                String.class, "return.authorized"))
                .contains("\"shipmentId\":{\"value\":1}", "\"operatorId\":{\"value\":7}")
                .doesNotContain(code.value());
    }

    @Test
    void shouldRecordFailedAttemptWithoutAuthorizingReturnForWrongCode() {
        final ReturnTokenCode code = returnTokenPort.issue(issueCommand()).getFirst().code();
        final ReturnTokenCodeCommand redemption = redemption(wrongCode(code));

        assertThatThrownBy(() -> returnTokenPort.redeem(redemption))
                .isInstanceOf(ReturnTokenRedemptionException.class);

        assertThat(activeToken(SHIPMENT_ID).getFailedAttempts()).isEqualTo(1);
        assertThat(outboxCount("return.authorized")).isZero();
    }

    private IssueReturnTokensCommand issueCommand() {
        return new IssueReturnTokensCommand(List.of(
                new IssueReturnTokenCommand(SHIPMENT_ID, DEPARTMENT_ID),
                new IssueReturnTokenCommand(OTHER_SHIPMENT_ID, DEPARTMENT_ID)), OPERATOR_ID, USER_ID);
    }

    private ReturnTokenCodeCommand redemption(final ReturnTokenCode code) {
        return new ReturnTokenCodeCommand(SHIPMENT_ID, code, OPERATOR_ID, USER_ID);
    }

    private ReturnTokenCode wrongCode(final ReturnTokenCode code) {
        return new ReturnTokenCode("000000".equals(code.value()) ? "111111" : "000000");
    }

    private ReturnToken activeToken(final ShipmentId shipmentId) {
        return returnTokenPort.getReturnToken(shipmentId, OPERATOR_ID);
    }

    private ReturnToken latestToken(final ShipmentId shipmentId) {
        return returnTokenRepository.findLatestByShipmentId(shipmentId, OPERATOR_ID).orElseThrow();
    }

    private Long outboxCount(final String eventType) {
        return jdbc.queryForObject("SELECT COUNT(*) FROM integration_event_outbox WHERE event_type = ?", Long.class,
                eventType);
    }
}
