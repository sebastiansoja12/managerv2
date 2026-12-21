package com.warehouse.handovertoken;

import static com.warehouse.handovertoken.HandoverTokenFixture.OPERATOR_ID;
import static com.warehouse.handovertoken.HandoverTokenFixture.RECIPIENT;
import static com.warehouse.handovertoken.HandoverTokenFixture.REQUESTED_AT;
import static com.warehouse.handovertoken.HandoverTokenFixture.SHIPMENT_ID;
import static com.warehouse.handovertoken.HandoverTokenFixture.TRACKING_NUMBER;
import static com.warehouse.handovertoken.HandoverTokenFixture.USER_ID;
import static com.warehouse.handovertoken.HandoverTokenFixture.requestId;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.UUID;

import org.junit.jupiter.api.Test;

import com.warehouse.handovertoken.application.event.HandoverTokenIssuedIntegrationEvent;
import com.warehouse.handovertoken.application.port.primary.command.IssueHandoverTokenCommand;
import com.warehouse.handovertoken.application.port.primary.command.RedeemHandoverTokenCommand;
import com.warehouse.handovertoken.domain.event.HandoverTokenIssued;
import com.warehouse.handovertoken.domain.vo.HandoverTokenCode;
import com.warehouse.handovertoken.infrastructure.adapter.primary.dto.HandoverTokenRedeemRequestDto;
import com.warehouse.handovertoken.infrastructure.adapter.primary.dto.ShipmentIdDto;
import com.warehouse.handovertoken.infrastructure.adapter.secondary.security.HmacHandoverTokenCodeHasher;

class HandoverTokenMaskingTest {

    private static final HandoverTokenCode CODE = new HandoverTokenCode("482913");

    @Test
    void shouldNotExposeRecipientOrCodeInIssuedEvent() {
        final HandoverTokenIssued issued = new HandoverTokenIssued(HandoverTokenFixture.issued().snapshot(),
                TRACKING_NUMBER, CODE, RECIPIENT, REQUESTED_AT);

        assertThat(issued.toString()).doesNotContain(RECIPIENT.email()).doesNotContain(RECIPIENT.firstName())
                .doesNotContain(CODE.value());
    }

    @Test
    void shouldNotExposeRecipientOrCodeInIssuedIntegrationEvent() {
        final HandoverTokenIssuedIntegrationEvent issued = new HandoverTokenIssuedIntegrationEvent(UUID.randomUUID(),
                SHIPMENT_ID, TRACKING_NUMBER, OPERATOR_ID, CODE.value(), RECIPIENT.email(), RECIPIENT.firstName(),
                RECIPIENT.countryCode(), REQUESTED_AT, REQUESTED_AT);

        assertThat(issued.toString()).doesNotContain(RECIPIENT.email()).doesNotContain(RECIPIENT.firstName())
                .doesNotContain(CODE.value());
    }

    @Test
    void shouldNotExposeRecipientInRecipientOrIssueCommand() {
        final IssueHandoverTokenCommand command = new IssueHandoverTokenCommand(requestId(1L), SHIPMENT_ID,
                TRACKING_NUMBER, OPERATOR_ID, RECIPIENT, REQUESTED_AT);

        assertThat(RECIPIENT.toString()).doesNotContain(RECIPIENT.email()).doesNotContain(RECIPIENT.firstName());
        assertThat(command.toString()).doesNotContain(RECIPIENT.email()).doesNotContain(RECIPIENT.firstName());
    }

    @Test
    void shouldNotExposeCodeInRedeemCommand() {
        final RedeemHandoverTokenCommand command = new RedeemHandoverTokenCommand(SHIPMENT_ID, CODE, OPERATOR_ID,
                USER_ID);

        assertThat(command.toString()).doesNotContain(CODE.value());
    }

    @Test
    void shouldNotExposeCodeInRedeemRequest() {
        final HandoverTokenRedeemRequestDto redeemRequest = new HandoverTokenRedeemRequestDto(new ShipmentIdDto(1L),
                CODE.value());

        assertThat(redeemRequest.toString()).doesNotContain(CODE.value());
    }

    @Test
    void shouldRejectBlankSecret() {
        assertThatThrownBy(() -> new HmacHandoverTokenCodeHasher(" "))
                .isInstanceOf(IllegalStateException.class)
                .hasMessage("Handover token configuration is incomplete: set HANDOVER_TOKEN_CODE_SECRET");
    }
}
