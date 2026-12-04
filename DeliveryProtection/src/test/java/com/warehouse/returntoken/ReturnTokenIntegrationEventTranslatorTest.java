package com.warehouse.returntoken;

import static com.warehouse.returntoken.ReturnTokenFixture.DEPARTMENT_ID;
import static com.warehouse.returntoken.ReturnTokenFixture.NOW;
import static com.warehouse.returntoken.ReturnTokenFixture.OPERATOR_ID;
import static com.warehouse.returntoken.ReturnTokenFixture.SHIPMENT_ID;
import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

import com.warehouse.returntoken.application.event.ReturnTokenIssuedIntegrationEvent;
import com.warehouse.returntoken.application.event.ReturnTokenRedeemedIntegrationEvent;
import com.warehouse.returntoken.application.listener.ReturnTokenIntegrationEventTranslator;
import com.warehouse.returntoken.domain.event.ReturnTokenIssued;
import com.warehouse.returntoken.domain.event.ReturnTokenRedeemed;
import com.warehouse.returntoken.domain.model.ReturnToken;

class ReturnTokenIntegrationEventTranslatorTest {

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
        assertThat(integrationEvent.eventKey()).isEqualTo(String.valueOf(SHIPMENT_ID.getValue()));
        assertThat(integrationEvent.toString()).doesNotContain(ReturnTokenFixture.CODE)
                .doesNotContain(returnToken.getTokenDigest());
    }

    @Test
    void shouldTranslateRedeemedEvent() {
        final ReturnToken returnToken = ReturnTokenFixture.issued();
        returnToken.redeem(SHIPMENT_ID, ReturnTokenFixture.digest(ReturnTokenFixture.CODE), NOW,
                ReturnTokenFixture.USER_ID);

        final ReturnTokenRedeemedIntegrationEvent integrationEvent = translator.translate(
                new ReturnTokenRedeemed(returnToken.snapshot(), NOW));

        assertThat(integrationEvent.returnTokenId()).isEqualTo(returnToken.getReturnTokenId());
        assertThat(integrationEvent.shipmentId()).isEqualTo(SHIPMENT_ID);
        assertThat(integrationEvent.occurredAt()).isEqualTo(NOW);
    }
}
