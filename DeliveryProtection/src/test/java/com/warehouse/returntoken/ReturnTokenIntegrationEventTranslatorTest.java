package com.warehouse.returntoken;

import static com.warehouse.returntoken.ReturnTokenFixture.DEPARTMENT_ID;
import static com.warehouse.returntoken.ReturnTokenFixture.MAX_FAILED_ATTEMPTS;
import static com.warehouse.returntoken.ReturnTokenFixture.NOW;
import static com.warehouse.returntoken.ReturnTokenFixture.OPERATOR_ID;
import static com.warehouse.returntoken.ReturnTokenFixture.SHIPMENT_ID;
import static com.warehouse.returntoken.ReturnTokenFixture.USER_ID;
import static org.assertj.core.api.Assertions.assertThat;

import java.time.Instant;

import org.junit.jupiter.api.Test;

import com.warehouse.eventoutbox.integration.annotation.IntegrationEventType;
import com.warehouse.returntoken.application.event.ReturnAuthorizedIntegrationEvent;
import com.warehouse.returntoken.application.event.ReturnTokenIntegrationEvent;
import com.warehouse.returntoken.application.event.ReturnTokenIssuedIntegrationEvent;
import com.warehouse.returntoken.application.event.ReturnTokenLockedIntegrationEvent;
import com.warehouse.returntoken.application.event.ReturnTokenRedeemedIntegrationEvent;
import com.warehouse.returntoken.application.event.ReturnTokenRevokedIntegrationEvent;
import com.warehouse.returntoken.application.event.ReturnTokenTopics;
import com.warehouse.returntoken.application.listener.ReturnTokenIntegrationEventTranslator;
import com.warehouse.returntoken.domain.event.ReturnAuthorized;
import com.warehouse.returntoken.domain.event.ReturnTokenIssued;
import com.warehouse.returntoken.domain.event.ReturnTokenLocked;
import com.warehouse.returntoken.domain.event.ReturnTokenRedeemed;
import com.warehouse.returntoken.domain.event.ReturnTokenRevoked;
import com.warehouse.returntoken.domain.enumeration.RevocationReason;
import com.warehouse.returntoken.domain.model.ReturnToken;

class ReturnTokenIntegrationEventTranslatorTest {

    private static final Instant PUBLISHED_AT = NOW.plusSeconds(30);

    private final ReturnTokenIntegrationEventTranslator translator = new ReturnTokenIntegrationEventTranslator();

    @Test
    void shouldTranslateIssuedEventWithoutCode() {
        final ReturnToken returnToken = ReturnTokenFixture.issued();

        final ReturnTokenIssuedIntegrationEvent integrationEvent = translator.translate(
                new ReturnTokenIssued(returnToken.snapshot(), NOW));

        assertThat(integrationEvent.returnTokenId()).isEqualTo(returnToken.getReturnTokenId());
        assertThat(integrationEvent.shipmentId()).isEqualTo(SHIPMENT_ID);
        assertThat(integrationEvent.departmentId()).isEqualTo(DEPARTMENT_ID);
        assertThat(integrationEvent.operatorId()).isEqualTo(OPERATOR_ID);
        assertThat(integrationEvent.expiresAt()).isEqualTo(returnToken.getExpiresAt());
        assertThat(integrationEvent.occurredAt()).isEqualTo(NOW);
        assertThat(integrationEvent.eventKey()).isEqualTo(String.valueOf(SHIPMENT_ID.value()));
        assertDoesNotExposeCode(integrationEvent, returnToken);
    }

    @Test
    void shouldTranslateRedeemedEvent() {
        final ReturnToken returnToken = ReturnTokenFixture.issued();
        returnToken.redeem(SHIPMENT_ID, ReturnTokenFixture.digest(ReturnTokenFixture.CODE), NOW, USER_ID);

        final ReturnTokenRedeemedIntegrationEvent integrationEvent = translator.translate(
                new ReturnTokenRedeemed(returnToken.snapshot(), NOW));

        assertThat(integrationEvent.returnTokenId()).isEqualTo(returnToken.getReturnTokenId());
        assertThat(integrationEvent.shipmentId()).isEqualTo(SHIPMENT_ID);
        assertThat(integrationEvent.departmentId()).isEqualTo(DEPARTMENT_ID);
        assertThat(integrationEvent.operatorId()).isEqualTo(OPERATOR_ID);
        assertThat(integrationEvent.occurredAt()).isEqualTo(NOW);
        assertThat(integrationEvent.eventKey()).isEqualTo(String.valueOf(SHIPMENT_ID.value()));
        assertDoesNotExposeCode(integrationEvent, returnToken);
    }

    @Test
    void shouldTranslateReturnAuthorizedEventWithRedeemingUser() {
        final ReturnToken returnToken = ReturnTokenFixture.issued();
        returnToken.redeem(SHIPMENT_ID, ReturnTokenFixture.digest(ReturnTokenFixture.CODE), NOW, USER_ID);

        final ReturnAuthorizedIntegrationEvent integrationEvent = translator.translate(
                new ReturnAuthorized(returnToken.snapshot(), NOW));

        assertThat(integrationEvent.returnTokenId()).isEqualTo(returnToken.getReturnTokenId());
        assertThat(integrationEvent.shipmentId()).isEqualTo(SHIPMENT_ID);
        assertThat(integrationEvent.departmentId()).isEqualTo(DEPARTMENT_ID);
        assertThat(integrationEvent.operatorId()).isEqualTo(OPERATOR_ID);
        assertThat(integrationEvent.authorizedBy()).isEqualTo(USER_ID);
        assertThat(integrationEvent.occurredAt()).isEqualTo(NOW);
        assertThat(integrationEvent.eventKey()).isEqualTo(String.valueOf(SHIPMENT_ID.value()));
        assertDoesNotExposeCode(integrationEvent, returnToken);
    }

    @Test
    void shouldTranslateRevokedEventWithRevocationReason() {
        final ReturnToken returnToken = ReturnTokenFixture.issued();
        returnToken.revoke(NOW, RevocationReason.REISSUED, USER_ID);

        final ReturnTokenRevokedIntegrationEvent integrationEvent = translator.translate(
                new ReturnTokenRevoked(returnToken.snapshot(), NOW));

        assertThat(integrationEvent.returnTokenId()).isEqualTo(returnToken.getReturnTokenId());
        assertThat(integrationEvent.shipmentId()).isEqualTo(SHIPMENT_ID);
        assertThat(integrationEvent.departmentId()).isEqualTo(DEPARTMENT_ID);
        assertThat(integrationEvent.operatorId()).isEqualTo(OPERATOR_ID);
        assertThat(integrationEvent.revocationReason()).isEqualTo(RevocationReason.REISSUED.name());
        assertThat(integrationEvent.occurredAt()).isEqualTo(NOW);
        assertThat(integrationEvent.eventKey()).isEqualTo(String.valueOf(SHIPMENT_ID.value()));
        assertDoesNotExposeCode(integrationEvent, returnToken);
    }

    @Test
    void shouldTranslateLockedEvent() {
        final ReturnToken returnToken = lockedReturnToken();

        final ReturnTokenLockedIntegrationEvent integrationEvent = translator.translate(
                new ReturnTokenLocked(returnToken.snapshot(), NOW));

        assertThat(integrationEvent.returnTokenId()).isEqualTo(returnToken.getReturnTokenId());
        assertThat(integrationEvent.shipmentId()).isEqualTo(SHIPMENT_ID);
        assertThat(integrationEvent.departmentId()).isEqualTo(DEPARTMENT_ID);
        assertThat(integrationEvent.operatorId()).isEqualTo(OPERATOR_ID);
        assertThat(integrationEvent.occurredAt()).isEqualTo(NOW);
        assertThat(integrationEvent.eventKey()).isEqualTo(String.valueOf(SHIPMENT_ID.value()));
        assertDoesNotExposeCode(integrationEvent, returnToken);
    }

    @Test
    void shouldTakeOccurredAtFromDomainEventTimestamp() {
        final ReturnToken returnToken = lockedReturnToken();
        final ReturnToken revokedToken = ReturnTokenFixture.issued();
        revokedToken.revoke(NOW, RevocationReason.REISSUED, USER_ID);

        assertThat(translator.translate(new ReturnTokenIssued(returnToken.snapshot(), PUBLISHED_AT)).occurredAt())
                .isEqualTo(PUBLISHED_AT);
        assertThat(translator.translate(new ReturnTokenLocked(returnToken.snapshot(), PUBLISHED_AT)).occurredAt())
                .isEqualTo(PUBLISHED_AT);
        assertThat(translator.translate(new ReturnTokenRevoked(revokedToken.snapshot(), PUBLISHED_AT)).occurredAt())
                .isEqualTo(PUBLISHED_AT);
        assertThat(translator.translate(new ReturnTokenRedeemed(returnToken.snapshot(), PUBLISHED_AT)).occurredAt())
                .isEqualTo(PUBLISHED_AT);
    }

    @Test
    void shouldAssignNewEventIdToEveryTranslation() {
        final ReturnTokenIssued domainEvent = new ReturnTokenIssued(ReturnTokenFixture.issued().snapshot(), NOW);

        final ReturnTokenIssuedIntegrationEvent first = translator.translate(domainEvent);
        final ReturnTokenIssuedIntegrationEvent second = translator.translate(domainEvent);

        assertThat(first.eventId()).isNotNull();
        assertThat(second.eventId()).isNotNull();
        assertThat(first.eventId()).isNotEqualTo(second.eventId());
    }

    @Test
    void shouldUseSameEventKeyForAllEventsOfOneShipment() {
        final ReturnToken returnToken = lockedReturnToken();
        final ReturnToken revokedToken = ReturnTokenFixture.issued();
        revokedToken.revoke(NOW, RevocationReason.REISSUED, USER_ID);
        final String expectedKey = String.valueOf(SHIPMENT_ID.value());

        assertThat(translator.translate(new ReturnTokenIssued(returnToken.snapshot(), NOW)).eventKey())
                .isEqualTo(expectedKey);
        assertThat(translator.translate(new ReturnTokenLocked(returnToken.snapshot(), NOW)).eventKey())
                .isEqualTo(expectedKey);
        assertThat(translator.translate(new ReturnTokenRevoked(revokedToken.snapshot(), NOW)).eventKey())
                .isEqualTo(expectedKey);
        assertThat(translator.translate(new ReturnTokenRedeemed(returnToken.snapshot(), NOW)).eventKey())
                .isEqualTo(expectedKey);
    }

    @Test
    void shouldPublishEachEventTypeToItsOwnTopic() {
        assertEventType(ReturnTokenIssuedIntegrationEvent.class, "return-token.issued", ReturnTokenTopics.ISSUED);
        assertEventType(ReturnTokenRevokedIntegrationEvent.class, "return-token.revoked", ReturnTokenTopics.REVOKED);
        assertEventType(ReturnTokenRedeemedIntegrationEvent.class, "return-token.redeemed",
                ReturnTokenTopics.REDEEMED);
        assertEventType(ReturnTokenLockedIntegrationEvent.class, "return-token.locked", ReturnTokenTopics.LOCKED);
        assertEventType(ReturnAuthorizedIntegrationEvent.class, "return.authorized",
                ReturnTokenTopics.RETURN_AUTHORIZED);
    }

    private ReturnToken lockedReturnToken() {
        final ReturnToken returnToken = ReturnTokenFixture.issued();
        for (int attempt = 0; attempt < MAX_FAILED_ATTEMPTS; attempt++) {
            returnToken.registerFailedAttempt(NOW, MAX_FAILED_ATTEMPTS);
        }
        return returnToken;
    }

    private void assertDoesNotExposeCode(final ReturnTokenIntegrationEvent integrationEvent,
                                         final ReturnToken returnToken) {
        assertThat(integrationEvent.toString())
                .doesNotContain(ReturnTokenFixture.CODE.value())
                .doesNotContain(returnToken.getTokenDigest());
    }

    private void assertEventType(final Class<? extends ReturnTokenIntegrationEvent> eventClass,
                                 final String expectedType, final String expectedTopic) {
        final IntegrationEventType eventType = eventClass.getAnnotation(IntegrationEventType.class);
        assertThat(eventType).isNotNull();
        assertThat(eventType.value()).isEqualTo(expectedType);
        assertThat(eventType.topic()).isEqualTo(expectedTopic);
        assertThat(eventType.version()).isEqualTo(1);
    }
}
