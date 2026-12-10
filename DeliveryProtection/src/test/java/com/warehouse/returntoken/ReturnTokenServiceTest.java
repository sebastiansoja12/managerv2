package com.warehouse.returntoken;

import static com.warehouse.returntoken.ReturnTokenFixture.CODE;
import static com.warehouse.returntoken.ReturnTokenFixture.CODE_HASHER;
import static com.warehouse.returntoken.ReturnTokenFixture.DEPARTMENT_ID;
import static com.warehouse.returntoken.ReturnTokenFixture.LIFETIME;
import static com.warehouse.returntoken.ReturnTokenFixture.MAX_FAILED_ATTEMPTS;
import static com.warehouse.returntoken.ReturnTokenFixture.NOW;
import static com.warehouse.returntoken.ReturnTokenFixture.OPERATOR_ID;
import static com.warehouse.returntoken.ReturnTokenFixture.OTHER_CODE;
import static com.warehouse.returntoken.ReturnTokenFixture.OTHER_SHIPMENT_ID;
import static com.warehouse.returntoken.ReturnTokenFixture.SHIPMENT_ID;
import static com.warehouse.returntoken.ReturnTokenFixture.USER_ID;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.Clock;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;

import com.warehouse.deliveryprotection.identificator.OperatorId;
import com.warehouse.eventoutbox.domain.model.DomainEvent;
import com.warehouse.returntoken.application.port.primary.command.IssueReturnTokenCommand;
import com.warehouse.returntoken.application.port.primary.command.IssueReturnTokensCommand;
import com.warehouse.returntoken.application.port.primary.command.RevokeReturnTokensCommand;
import com.warehouse.returntoken.application.port.primary.command.ReturnPackageRequest;
import com.warehouse.returntoken.application.port.primary.command.ReturnTokenCodeCommand;
import com.warehouse.returntoken.application.port.primary.result.ReturnPackageResponse;
import com.warehouse.returntoken.application.service.ReturnTokenService;
import com.warehouse.returntoken.domain.enumeration.ReturnTokenStatus;
import com.warehouse.returntoken.domain.enumeration.ReturnTokenVerification;
import com.warehouse.returntoken.domain.enumeration.RevocationReason;
import com.warehouse.returntoken.domain.event.ReturnAuthorized;
import com.warehouse.returntoken.domain.event.ReturnTokenIssued;
import com.warehouse.returntoken.domain.event.ReturnTokenLocked;
import com.warehouse.returntoken.domain.event.ReturnTokenRedeemed;
import com.warehouse.returntoken.domain.event.ReturnTokenRevoked;
import com.warehouse.returntoken.domain.exception.ReturnTokenNotFoundException;
import com.warehouse.returntoken.domain.exception.ReturnTokenRedemptionException;
import com.warehouse.returntoken.domain.model.ReturnToken;
import com.warehouse.returntoken.domain.service.ReturnTokenCodeGenerator;
import com.warehouse.returntoken.domain.model.ReturnTokenFactory;
import com.warehouse.returntoken.domain.vo.ReturnTokenCode;

class ReturnTokenServiceTest {

    private final Clock clock = Clock.fixed(NOW, ZoneOffset.UTC);
    private final InMemoryReturnTokenRepository returnTokenRepository = new InMemoryReturnTokenRepository();
    private final List<DomainEvent> publishedEvents = new ArrayList<>();
    private final ReturnTokenService returnTokenService = new ReturnTokenService(returnTokenRepository,
            new ReturnTokenFactory(clock, LIFETIME, new ReturnTokenCodeGenerator(), CODE_HASHER), CODE_HASHER,
            publishedEvents::add, clock, MAX_FAILED_ATTEMPTS);

    @Test
    void shouldReturnCodeAndStoreOnlyDigestWhenSigning() {
        final ReturnPackageResponse response = sign();

        assertThat(response.code().value()).matches("\\d{6}");
        assertThat(response.returnToken().getTokenDigest()).isEqualTo(CODE_HASHER.hash(response.code()));
        assertThat(publishedEventTypes()).containsExactly(ReturnTokenIssued.class);
    }

    @Test
    void shouldRevokePreviousActiveTokenWhenSigningAgain() {
        final ReturnPackageResponse first = sign();

        final ReturnPackageResponse second = sign();

        assertThat(first.returnToken().getStatus()).isEqualTo(ReturnTokenStatus.REVOKED);
        assertThat(first.returnToken().getRevocationReason()).isEqualTo(RevocationReason.REISSUED);
        assertThat(first.returnToken().getRevokedBy()).isEqualTo(USER_ID);
        assertThat(second.returnToken().getStatus()).isEqualTo(ReturnTokenStatus.ISSUED);
        assertThat(returnTokenRepository.all())
                .filteredOn(returnToken -> ReturnTokenStatus.ISSUED.equals(returnToken.getStatus()))
                .hasSize(1);
        assertThat(publishedEventTypes())
                .containsExactly(ReturnTokenIssued.class, ReturnTokenRevoked.class, ReturnTokenIssued.class);
    }

    @Test
    void shouldReturnActiveTokenForShipment() {
        final ReturnPackageResponse signed = sign();

        final ReturnToken returnToken = returnTokenService.findByShipmentId(SHIPMENT_ID, OPERATOR_ID);

        assertThat(returnToken.getReturnTokenId()).isEqualTo(signed.returnToken().getReturnTokenId());
        assertThat(returnToken.getExpiresAt()).isEqualTo(NOW.plus(LIFETIME));
    }

    @Test
    void shouldThrowWhenShipmentHasNoActiveToken() {
        assertThatThrownBy(() -> returnTokenService.findByShipmentId(SHIPMENT_ID, OPERATOR_ID))
                .isInstanceOf(ReturnTokenNotFoundException.class);
    }

    @Test
    void shouldBeValidForIssuedToken() {
        returnTokenRepository.createOrUpdate(ReturnTokenFixture.issued());

        final ReturnTokenVerification verification = returnTokenService.verify(command(CODE, OPERATOR_ID));

        assertThat(verification).isEqualTo(ReturnTokenVerification.VALID);
    }

    @Test
    void shouldBeInvalidWhenTokenBelongsToAnotherOperator() {
        returnTokenRepository.createOrUpdate(ReturnTokenFixture.issued());

        final ReturnTokenVerification verification = returnTokenService.verify(
                command(CODE, new OperatorId(99L)));

        assertThat(verification).isEqualTo(ReturnTokenVerification.INVALID);
    }

    @Test
    void shouldCountFailedAttemptForWrongCode() {
        final ReturnToken returnToken = ReturnTokenFixture.issued();
        returnTokenRepository.createOrUpdate(returnToken);

        final ReturnTokenVerification verification = returnTokenService.verify(command(OTHER_CODE, OPERATOR_ID));

        assertThat(verification).isEqualTo(ReturnTokenVerification.INVALID);
        assertThat(returnToken.getFailedAttempts()).isEqualTo(1);
        assertThat(publishedEvents).isEmpty();
    }

    @Test
    void shouldLockTokenAndPublishLockedEventAfterMaxFailedAttempts() {
        final ReturnToken returnToken = ReturnTokenFixture.issued();
        returnTokenRepository.createOrUpdate(returnToken);

        for (int attempt = 0; attempt < MAX_FAILED_ATTEMPTS; attempt++) {
            returnTokenService.verify(command(OTHER_CODE, OPERATOR_ID));
        }

        assertThat(returnToken.getStatus()).isEqualTo(ReturnTokenStatus.LOCKED);
        assertThat(returnTokenService.verify(command(CODE, OPERATOR_ID))).isEqualTo(ReturnTokenVerification.LOCKED);
        assertThat(publishedEventTypes()).containsExactly(ReturnTokenLocked.class);
    }

    @Test
    void shouldConsumeTokenAndPublishRedeemedEventWhenRedeemed() {
        final ReturnToken returnToken = ReturnTokenFixture.issued();
        returnTokenRepository.createOrUpdate(returnToken);

        returnTokenService.redeem(command(CODE, OPERATOR_ID));

        assertThat(returnToken.getStatus()).isEqualTo(ReturnTokenStatus.CONSUMED);
        assertThat(returnToken.getRedeemedBy()).isEqualTo(USER_ID);
        assertThat(returnTokenService.verify(command(CODE, OPERATOR_ID))).isEqualTo(ReturnTokenVerification.CONSUMED);
        assertThat(publishedEventTypes()).containsExactly(ReturnTokenRedeemed.class, ReturnAuthorized.class);
    }

    @Test
    void shouldCountFailedAttemptWhenRedeemingWrongCode() {
        final ReturnToken returnToken = ReturnTokenFixture.issued();
        returnTokenRepository.createOrUpdate(returnToken);

        final ReturnTokenCodeCommand wrongCodeCommand = command(OTHER_CODE, OPERATOR_ID);

        assertThatThrownBy(() -> returnTokenService.redeem(wrongCodeCommand))
                .isInstanceOf(ReturnTokenRedemptionException.class)
                .hasFieldOrPropertyWithValue("verification", ReturnTokenVerification.INVALID);
        assertThat(returnToken.getFailedAttempts()).isEqualTo(1);
    }

    @Test
    void shouldRejectRedemptionWhenShipmentHasNoToken() {
        final ReturnTokenCodeCommand command = command(CODE, OPERATOR_ID);

        assertThatThrownBy(() -> returnTokenService.redeem(command))
                .isInstanceOf(ReturnTokenRedemptionException.class)
                .hasFieldOrPropertyWithValue("verification", ReturnTokenVerification.INVALID);
        assertThat(publishedEvents).isEmpty();
    }

    @Test
    void shouldIssueCodeForEveryRequestedReturn() {
        final List<ReturnPackageResponse> responses = returnTokenService.issueAll(new IssueReturnTokensCommand(List.of(
                new IssueReturnTokenCommand(SHIPMENT_ID, DEPARTMENT_ID),
                new IssueReturnTokenCommand(OTHER_SHIPMENT_ID, DEPARTMENT_ID)), OPERATOR_ID, USER_ID));

        assertThat(responses).extracting(ReturnPackageResponse::shipmentId)
                .containsExactly(SHIPMENT_ID, OTHER_SHIPMENT_ID);
        assertThat(responses).extracting(response -> response.code().value())
                .allMatch(code -> code.matches("\\d{6}"));
        assertThat(publishedEventTypes()).containsExactly(ReturnTokenIssued.class, ReturnTokenIssued.class);
    }

    @Test
    void shouldRevokeActiveTokensAsCompensation() {
        final ReturnPackageResponse signed = sign();
        publishedEvents.clear();

        returnTokenService.revokeAll(new RevokeReturnTokensCommand(List.of(SHIPMENT_ID, OTHER_SHIPMENT_ID),
                OPERATOR_ID, USER_ID));

        assertThat(signed.returnToken().getStatus()).isEqualTo(ReturnTokenStatus.REVOKED);
        assertThat(signed.returnToken().getRevocationReason()).isEqualTo(RevocationReason.COMPENSATED);
        assertThat(publishedEventTypes()).containsExactly(ReturnTokenRevoked.class);
    }

    @Test
    void shouldIgnoreRepeatedCompensation() {
        sign();
        final RevokeReturnTokensCommand command = new RevokeReturnTokensCommand(List.of(SHIPMENT_ID), OPERATOR_ID,
                USER_ID);
        returnTokenService.revokeAll(command);
        publishedEvents.clear();

        returnTokenService.revokeAll(command);

        assertThat(publishedEvents).isEmpty();
    }

    private ReturnPackageResponse sign() {
        return returnTokenService.sign(new ReturnPackageRequest(SHIPMENT_ID, DEPARTMENT_ID, null, false),
                OPERATOR_ID, USER_ID);
    }

    private List<Class<?>> publishedEventTypes() {
        return publishedEvents.stream()
                .<Class<?>>map(Object::getClass)
                .toList();
    }

    private ReturnTokenCodeCommand command(final ReturnTokenCode code, final OperatorId operatorId) {
        return new ReturnTokenCodeCommand(SHIPMENT_ID, code, operatorId, USER_ID);
    }
}
