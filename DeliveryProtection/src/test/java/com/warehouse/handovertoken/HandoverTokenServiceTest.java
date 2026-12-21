package com.warehouse.handovertoken;

import static com.warehouse.handovertoken.HandoverTokenFixture.CODE_HASHER;
import static com.warehouse.handovertoken.HandoverTokenFixture.LIFETIME;
import static com.warehouse.handovertoken.HandoverTokenFixture.MAX_FAILED_ATTEMPTS;
import static com.warehouse.handovertoken.HandoverTokenFixture.OPERATOR_ID;
import static com.warehouse.handovertoken.HandoverTokenFixture.RECIPIENT;
import static com.warehouse.handovertoken.HandoverTokenFixture.REQUESTED_AT;
import static com.warehouse.handovertoken.HandoverTokenFixture.SHIPMENT_ID;
import static com.warehouse.handovertoken.HandoverTokenFixture.TRACKING_NUMBER;
import static com.warehouse.handovertoken.HandoverTokenFixture.USER_ID;
import static com.warehouse.handovertoken.HandoverTokenFixture.requestId;
import static org.assertj.core.api.Assertions.assertThat;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import org.junit.jupiter.api.Test;

import com.warehouse.deliveryprotection.identificator.HandoverTokenRequestId;
import com.warehouse.deliveryprotection.identificator.OperatorId;
import com.warehouse.eventoutbox.domain.model.DomainEvent;
import com.warehouse.handovertoken.application.port.primary.command.IssueHandoverTokenCommand;
import com.warehouse.handovertoken.application.port.primary.command.RedeemHandoverTokenCommand;
import com.warehouse.handovertoken.application.service.HandoverTokenService;
import com.warehouse.handovertoken.domain.enumeration.HandoverTokenStatus;
import com.warehouse.handovertoken.domain.enumeration.HandoverTokenVerification;
import com.warehouse.handovertoken.domain.enumeration.RevocationReason;
import com.warehouse.handovertoken.domain.event.HandoverTokenIssued;
import com.warehouse.handovertoken.domain.model.HandoverToken;
import com.warehouse.handovertoken.domain.model.HandoverTokenFactory;
import com.warehouse.handovertoken.domain.service.HandoverTokenCodeGenerator;
import com.warehouse.handovertoken.domain.vo.HandoverTokenCode;

class HandoverTokenServiceTest {

    private final Clock clock = Clock.fixed(REQUESTED_AT.plusSeconds(5), ZoneOffset.UTC);
    private final InMemoryHandoverTokenRepository handoverTokenRepository = new InMemoryHandoverTokenRepository();
    private final List<DomainEvent> publishedEvents = new ArrayList<>();
    private final HandoverTokenService handoverTokenService = new HandoverTokenService(handoverTokenRepository,
            new HandoverTokenFactory(clock, LIFETIME, new HandoverTokenCodeGenerator(), CODE_HASHER),
            publishedEvents::add, clock, CODE_HASHER, MAX_FAILED_ATTEMPTS);

    @Test
    void shouldIssueTokenAndPublishCode() {
        handoverTokenService.issue(command(requestId(1L), REQUESTED_AT));

        assertThat(handoverTokenRepository.all()).hasSize(1);
        final HandoverToken handoverToken = handoverTokenRepository.all().get(0);
        assertThat(handoverToken.getStatus()).isEqualTo(HandoverTokenStatus.ISSUED);
        assertThat(handoverToken.getExpiresAt()).isEqualTo(REQUESTED_AT.plus(LIFETIME));
        assertThat(publishedEvents).hasSize(1);
        final HandoverTokenIssued issued = (HandoverTokenIssued) publishedEvents.get(0);
        assertThat(issued.code().value()).matches("\\d{6}");
        assertThat(CODE_HASHER.hash(SHIPMENT_ID, issued.code())).isEqualTo(handoverToken.getTokenDigest());
        assertThat(issued.trackingNumber()).isEqualTo(TRACKING_NUMBER);
        assertThat(issued.recipient()).isEqualTo(RECIPIENT);
        assertThat(issued.snapshot().handoverTokenId()).isEqualTo(handoverToken.getHandoverTokenId());
    }

    @Test
    void shouldIgnoreRepeatedRequest() {
        final IssueHandoverTokenCommand command = command(requestId(1L), REQUESTED_AT);

        handoverTokenService.issue(command);
        handoverTokenService.issue(command);

        assertThat(handoverTokenRepository.all()).hasSize(1);
        assertThat(publishedEvents).hasSize(1);
    }

    @Test
    void shouldRevokePreviousTokenOnNextRequest() {
        handoverTokenService.issue(command(requestId(1L), REQUESTED_AT));
        handoverTokenService.issue(command(requestId(2L), REQUESTED_AT.plusSeconds(1)));

        assertThat(handoverTokenRepository.all()).extracting(HandoverToken::getStatus)
                .containsExactly(HandoverTokenStatus.REVOKED, HandoverTokenStatus.ISSUED);
        assertThat(handoverTokenRepository.all().get(0).getRevocationReason()).isEqualTo(RevocationReason.REISSUED);
        assertThat(publishedEvents).hasSize(2);
    }

    @Test
    void shouldIssueForRequestWithSameTimeAsCurrentToken() {
        handoverTokenService.issue(command(requestId(1L), REQUESTED_AT));
        handoverTokenService.issue(command(requestId(2L), REQUESTED_AT));

        assertThat(handoverTokenRepository.all()).extracting(HandoverToken::getStatus)
                .containsExactly(HandoverTokenStatus.REVOKED, HandoverTokenStatus.ISSUED);
    }

    @Test
    void shouldIgnoreRequestOlderThanCurrentToken() {
        handoverTokenService.issue(command(requestId(1L), REQUESTED_AT));
        publishedEvents.clear();

        handoverTokenService.issue(command(requestId(2L), REQUESTED_AT.minus(Duration.ofHours(1))));

        assertThat(handoverTokenRepository.all()).hasSize(1);
        assertThat(handoverTokenRepository.all().get(0).getStatus()).isEqualTo(HandoverTokenStatus.ISSUED);
        assertThat(publishedEvents).isEmpty();
    }

    @Test
    void shouldIgnoreRequestPastItsLifetime() {
        final Instant now = clock.instant();

        handoverTokenService.issue(command(requestId(1L), now.minus(LIFETIME)));

        assertThat(handoverTokenRepository.all()).isEmpty();
        assertThat(publishedEvents).isEmpty();
    }

    @Test
    void shouldReportNotIssuedWithoutToken() {
        final HandoverTokenVerification verification = handoverTokenService.redeem(redeemCommand(
                new HandoverTokenCode("123456"), OPERATOR_ID));

        assertThat(verification).isEqualTo(HandoverTokenVerification.NOT_ISSUED);
    }

    @Test
    void shouldReportNotIssuedWithoutTokenAndWithoutCode() {
        final HandoverTokenVerification verification = handoverTokenService.redeem(redeemCommand(null, OPERATOR_ID));

        assertThat(verification).isEqualTo(HandoverTokenVerification.NOT_ISSUED);
    }

    @Test
    void shouldRequireCodeWithoutCountingAttempt() {
        issueToken();

        for (final HandoverTokenCode blankCode : Arrays.asList(null, new HandoverTokenCode(null),
                new HandoverTokenCode(""), new HandoverTokenCode("  "))) {
            final HandoverTokenVerification verification = handoverTokenService.redeem(redeemCommand(blankCode,
                    OPERATOR_ID));

            assertThat(verification).isEqualTo(HandoverTokenVerification.CODE_REQUIRED);
        }
        assertThat(handoverTokenRepository.all().get(0).getFailedAttempts()).isZero();
        assertThat(handoverTokenRepository.all().get(0).getStatus()).isEqualTo(HandoverTokenStatus.ISSUED);
    }

    @Test
    void shouldRequireCodeForConsumedToken() {
        final HandoverTokenCode code = issueToken();
        handoverTokenService.redeem(redeemCommand(code, OPERATOR_ID));

        final HandoverTokenVerification verification = handoverTokenService.redeem(redeemCommand(null, OPERATOR_ID));

        assertThat(verification).isEqualTo(HandoverTokenVerification.CODE_REQUIRED);
    }

    @Test
    void shouldReportNotIssuedForRevokedToken() {
        final HandoverTokenCode code = issueToken();
        revokeStoredToken();

        final HandoverTokenVerification verification = handoverTokenService.redeem(redeemCommand(code, OPERATOR_ID));

        assertThat(verification).isEqualTo(HandoverTokenVerification.NOT_ISSUED);
        assertThat(handoverTokenRepository.all().get(0).getFailedAttempts()).isZero();
    }

    @Test
    void shouldReportNotIssuedForRevokedTokenWithoutCode() {
        issueToken();
        revokeStoredToken();

        final HandoverTokenVerification verification = handoverTokenService.redeem(redeemCommand(null, OPERATOR_ID));

        assertThat(verification).isEqualTo(HandoverTokenVerification.NOT_ISSUED);
    }

    @Test
    void shouldRedeemMatchingCode() {
        final HandoverTokenCode code = issueToken();

        final HandoverTokenVerification verification = handoverTokenService.redeem(redeemCommand(code, OPERATOR_ID));

        assertThat(verification).isEqualTo(HandoverTokenVerification.CONFIRMED);
        final HandoverToken handoverToken = handoverTokenRepository.all().get(0);
        assertThat(handoverToken.getStatus()).isEqualTo(HandoverTokenStatus.CONSUMED);
        assertThat(handoverToken.getRedeemedBy()).isEqualTo(USER_ID);
        assertThat(handoverToken.getConsumedAt()).isEqualTo(clock.instant());
    }

    @Test
    void shouldConfirmRepeatedRedemption() {
        final HandoverTokenCode code = issueToken();
        handoverTokenService.redeem(redeemCommand(code, OPERATOR_ID));

        final HandoverTokenVerification verification = handoverTokenService.redeem(redeemCommand(code, OPERATOR_ID));

        assertThat(verification).isEqualTo(HandoverTokenVerification.CONFIRMED);
        assertThat(handoverTokenRepository.all().get(0).getStatus()).isEqualTo(HandoverTokenStatus.CONSUMED);
    }

    @Test
    void shouldCountInvalidCode() {
        issueToken();

        final HandoverTokenVerification verification = handoverTokenService.redeem(redeemCommand(
                new HandoverTokenCode("000000"), OPERATOR_ID));

        assertThat(verification).isEqualTo(HandoverTokenVerification.INVALID);
        assertThat(handoverTokenRepository.all().get(0).getFailedAttempts()).isEqualTo(1);
        assertThat(handoverTokenRepository.all().get(0).getStatus()).isEqualTo(HandoverTokenStatus.ISSUED);
    }

    @Test
    void shouldLockAfterMaxFailedAttempts() {
        final HandoverTokenCode code = issueToken();
        final HandoverTokenCode wrongCode = new HandoverTokenCode("not-the-code");

        for (int attempt = 0; attempt < MAX_FAILED_ATTEMPTS; attempt++) {
            handoverTokenService.redeem(redeemCommand(wrongCode, OPERATOR_ID));
        }
        final HandoverTokenVerification verification = handoverTokenService.redeem(redeemCommand(code, OPERATOR_ID));

        assertThat(handoverTokenRepository.all().get(0).getStatus()).isEqualTo(HandoverTokenStatus.LOCKED);
        assertThat(verification).isEqualTo(HandoverTokenVerification.LOCKED);
    }

    @Test
    void shouldReportExpiredForMatchingCodeAfterLifetime() {
        final HandoverTokenCode code = issueToken();
        final Clock lateClock = Clock.fixed(REQUESTED_AT.plus(LIFETIME).plusSeconds(1), ZoneOffset.UTC);
        final HandoverTokenService lateService = new HandoverTokenService(handoverTokenRepository,
                new HandoverTokenFactory(lateClock, LIFETIME, new HandoverTokenCodeGenerator(), CODE_HASHER),
                publishedEvents::add, lateClock, CODE_HASHER, MAX_FAILED_ATTEMPTS);

        final HandoverTokenVerification verification = lateService.redeem(redeemCommand(code, OPERATOR_ID));

        assertThat(verification).isEqualTo(HandoverTokenVerification.EXPIRED);
        assertThat(handoverTokenRepository.all().get(0).getStatus()).isEqualTo(HandoverTokenStatus.ISSUED);
    }

    @Test
    void shouldNotFindTokenOfAnotherOperator() {
        final HandoverTokenCode code = issueToken();

        final HandoverTokenVerification verification = handoverTokenService.redeem(redeemCommand(code,
                new OperatorId(99L)));

        assertThat(verification).isEqualTo(HandoverTokenVerification.NOT_ISSUED);
        assertThat(handoverTokenRepository.all().get(0).getStatus()).isEqualTo(HandoverTokenStatus.ISSUED);
    }

    private void revokeStoredToken() {
        final HandoverToken handoverToken = handoverTokenRepository.all().get(0);
        handoverToken.revoke(clock.instant(), RevocationReason.REISSUED);
        handoverTokenRepository.createOrUpdate(handoverToken);
    }

    private HandoverTokenCode issueToken() {
        handoverTokenService.issue(command(requestId(1L), REQUESTED_AT));
        return ((HandoverTokenIssued) publishedEvents.get(0)).code();
    }

    private RedeemHandoverTokenCommand redeemCommand(final HandoverTokenCode code, final OperatorId operatorId) {
        return new RedeemHandoverTokenCommand(SHIPMENT_ID, code, operatorId, USER_ID);
    }

    private IssueHandoverTokenCommand command(final HandoverTokenRequestId requestId, final Instant requestedAt) {
        return new IssueHandoverTokenCommand(requestId, SHIPMENT_ID, TRACKING_NUMBER, OPERATOR_ID, RECIPIENT,
                requestedAt);
    }
}
