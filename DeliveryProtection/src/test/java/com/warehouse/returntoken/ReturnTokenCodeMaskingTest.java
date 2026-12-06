package com.warehouse.returntoken;

import static com.warehouse.returntoken.ReturnTokenFixture.CODE;
import static com.warehouse.returntoken.ReturnTokenFixture.OPERATOR_ID;
import static com.warehouse.returntoken.ReturnTokenFixture.SHIPMENT_ID;
import static com.warehouse.returntoken.ReturnTokenFixture.USER_ID;
import static org.assertj.core.api.Assertions.assertThat;

import java.time.Instant;
import java.util.List;

import org.junit.jupiter.api.Test;

import com.warehouse.returntoken.application.port.primary.command.ReturnTokenCodeCommand;
import com.warehouse.returntoken.infrastructure.adapter.primary.dto.ReturnTokenDto;
import com.warehouse.returntoken.infrastructure.adapter.primary.dto.ReturnTokenIssuanceResponseDto;
import com.warehouse.returntoken.infrastructure.adapter.primary.dto.ReturnTokenVerifyRequestDto;
import com.warehouse.returntoken.infrastructure.adapter.primary.dto.ShipmentIdDto;

class ReturnTokenCodeMaskingTest {

    @Test
    void shouldNotExposeCodeInVerificationCommand() {
        final ReturnTokenCodeCommand command = new ReturnTokenCodeCommand(SHIPMENT_ID, CODE, OPERATOR_ID, USER_ID);

        assertThat(command.toString()).doesNotContain(CODE.value());
    }

    @Test
    void shouldNotExposeCodeInVerificationRequest() {
        final ReturnTokenVerifyRequestDto verifyRequest = new ReturnTokenVerifyRequestDto(new ShipmentIdDto(1L),
                CODE.value());

        assertThat(verifyRequest.toString()).doesNotContain(CODE.value());
    }

    @Test
    void shouldNotExposeCodeInIssuedTokenResponse() {
        final ReturnTokenDto returnToken = new ReturnTokenDto(CODE.value(), new ShipmentIdDto(1L),
                Instant.parse("2026-12-04T10:00:00Z"));

        assertThat(returnToken.toString()).doesNotContain(CODE.value());
    }

    @Test
    void shouldNotExposeCodeInIssuanceResponse() {
        final ReturnTokenIssuanceResponseDto response = new ReturnTokenIssuanceResponseDto(List.of(
                new ReturnTokenDto(CODE.value(), new ShipmentIdDto(1L), Instant.parse("2026-12-04T10:00:00Z"))));

        assertThat(response.toString()).doesNotContain(CODE.value());
    }
}
