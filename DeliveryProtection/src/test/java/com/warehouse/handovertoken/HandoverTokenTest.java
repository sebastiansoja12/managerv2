package com.warehouse.handovertoken;

import static com.warehouse.handovertoken.HandoverTokenFixture.DIGEST;
import static com.warehouse.handovertoken.HandoverTokenFixture.LIFETIME;
import static com.warehouse.handovertoken.HandoverTokenFixture.MAX_FAILED_ATTEMPTS;
import static com.warehouse.handovertoken.HandoverTokenFixture.OTHER_DIGEST;
import static com.warehouse.handovertoken.HandoverTokenFixture.REQUESTED_AT;
import static com.warehouse.handovertoken.HandoverTokenFixture.USER_ID;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.Duration;

import org.junit.jupiter.api.Test;

import com.warehouse.handovertoken.domain.enumeration.HandoverTokenStatus;
import com.warehouse.handovertoken.domain.enumeration.HandoverTokenVerification;
import com.warehouse.handovertoken.domain.enumeration.RevocationReason;
import com.warehouse.handovertoken.domain.exception.HandoverTokenRedemptionException;
import com.warehouse.handovertoken.domain.model.HandoverToken;
import com.warehouse.handovertoken.domain.vo.HandoverTokenCode;

class HandoverTokenTest {

    @Test
    void shouldConfirmMatchingCode() {
        final HandoverToken handoverToken = HandoverTokenFixture.issued();

        final HandoverTokenVerification verification = handoverToken.verify(DIGEST,
                REQUESTED_AT.plus(Duration.ofHours(1)));

        assertThat(verification).isEqualTo(HandoverTokenVerification.CONFIRMED);
    }

    @Test
    void shouldConfirmSameCodeAgainAfterRedemption() {
        final HandoverToken handoverToken = HandoverTokenFixture.issued();

        handoverToken.redeem(DIGEST, REQUESTED_AT.plus(Duration.ofHours(1)), USER_ID);

        assertThat(handoverToken.getStatus()).isEqualTo(HandoverTokenStatus.CONSUMED);
        assertThat(handoverToken.getRedeemedBy()).isEqualTo(USER_ID);
        assertThat(handoverToken.verify(DIGEST, REQUESTED_AT.plus(Duration.ofHours(2))))
                .isEqualTo(HandoverTokenVerification.CONFIRMED);
        assertThat(handoverToken.verify(DIGEST, REQUESTED_AT.plus(Duration.ofHours(25))))
                .isEqualTo(HandoverTokenVerification.CONFIRMED);
    }

    @Test
    void shouldRejectOtherCodeAfterRedemption() {
        final HandoverToken handoverToken = HandoverTokenFixture.issued();
        handoverToken.redeem(DIGEST, REQUESTED_AT.plus(Duration.ofHours(1)), USER_ID);

        final HandoverTokenVerification verification = handoverToken.verify(OTHER_DIGEST,
                REQUESTED_AT.plus(Duration.ofHours(2)));

        assertThat(verification).isEqualTo(HandoverTokenVerification.INVALID);
    }

    @Test
    void shouldExpireAtTheEndOfLifetime() {
        final HandoverToken handoverToken = HandoverTokenFixture.issued();

        final HandoverTokenVerification verification = handoverToken.verify(DIGEST, REQUESTED_AT.plus(LIFETIME));

        assertThat(verification).isEqualTo(HandoverTokenVerification.EXPIRED);
    }

    @Test
    void shouldLockAfterFifthFailedAttempt() {
        final HandoverToken handoverToken = HandoverTokenFixture.issued();

        for (int attempt = 1; attempt < MAX_FAILED_ATTEMPTS; attempt++) {
            handoverToken.registerFailedAttempt(REQUESTED_AT.plusSeconds(attempt), MAX_FAILED_ATTEMPTS);
        }
        assertThat(handoverToken.getStatus()).isEqualTo(HandoverTokenStatus.ISSUED);

        handoverToken.registerFailedAttempt(REQUESTED_AT.plusSeconds(MAX_FAILED_ATTEMPTS), MAX_FAILED_ATTEMPTS);

        assertThat(handoverToken.getStatus()).isEqualTo(HandoverTokenStatus.LOCKED);
        assertThat(handoverToken.verify(DIGEST, REQUESTED_AT.plusSeconds(60)))
                .isEqualTo(HandoverTokenVerification.LOCKED);
    }

    @Test
    void shouldTreatRevokedTokenAsInvalid() {
        final HandoverToken handoverToken = HandoverTokenFixture.issued();

        handoverToken.revoke(REQUESTED_AT.plusSeconds(1), RevocationReason.REISSUED);

        assertThat(handoverToken.getStatus()).isEqualTo(HandoverTokenStatus.REVOKED);
        assertThat(handoverToken.getRevocationReason()).isEqualTo(RevocationReason.REISSUED);
        assertThat(handoverToken.verify(DIGEST, REQUESTED_AT.plusSeconds(2)))
                .isEqualTo(HandoverTokenVerification.INVALID);
    }

    @Test
    void shouldRefuseRedemptionOfWrongCode() {
        final HandoverToken handoverToken = HandoverTokenFixture.issued();

        assertThatThrownBy(() -> handoverToken.redeem(OTHER_DIGEST, REQUESTED_AT.plusSeconds(1), USER_ID))
                .isInstanceOf(HandoverTokenRedemptionException.class);
        assertThat(handoverToken.getStatus()).isEqualTo(HandoverTokenStatus.ISSUED);
    }

    @Test
    void shouldMaskCodeInText() {
        final HandoverTokenCode code = new HandoverTokenCode("123456");

        assertThat(code.toString()).doesNotContain("123456");
    }
}
