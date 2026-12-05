package com.warehouse.returntoken;

import static com.warehouse.returntoken.ReturnTokenFixture.CODE;
import static com.warehouse.returntoken.ReturnTokenFixture.MAX_FAILED_ATTEMPTS;
import static com.warehouse.returntoken.ReturnTokenFixture.NOW;
import static com.warehouse.returntoken.ReturnTokenFixture.OTHER_CODE;
import static com.warehouse.returntoken.ReturnTokenFixture.OTHER_SHIPMENT_ID;
import static com.warehouse.returntoken.ReturnTokenFixture.SHIPMENT_ID;
import static com.warehouse.returntoken.ReturnTokenFixture.USER_ID;
import static com.warehouse.returntoken.ReturnTokenFixture.digest;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;

import com.warehouse.returntoken.domain.enumeration.ReturnTokenStatus;
import com.warehouse.returntoken.domain.enumeration.ReturnTokenVerification;
import com.warehouse.returntoken.domain.enumeration.RevocationReason;
import com.warehouse.returntoken.domain.exception.ReturnTokenRedemptionException;
import com.warehouse.returntoken.domain.model.ReturnToken;

class ReturnTokenTest {

    @Test
    void shouldBeValidForMatchingShipmentAndCode() {
        final ReturnToken returnToken = ReturnTokenFixture.issued();

        final ReturnTokenVerification verification = returnToken.verify(SHIPMENT_ID, digest(CODE), NOW);

        assertThat(verification).isEqualTo(ReturnTokenVerification.VALID);
    }

    @Test
    void shouldBeInvalidForAnotherShipment() {
        final ReturnToken returnToken = ReturnTokenFixture.issued();

        final ReturnTokenVerification verification = returnToken.verify(OTHER_SHIPMENT_ID, digest(CODE), NOW);

        assertThat(verification).isEqualTo(ReturnTokenVerification.INVALID);
    }

    @Test
    void shouldBeInvalidForAnotherCode() {
        final ReturnToken returnToken = ReturnTokenFixture.issued();

        final ReturnTokenVerification verification = returnToken.verify(SHIPMENT_ID, digest(OTHER_CODE), NOW);

        assertThat(verification).isEqualTo(ReturnTokenVerification.INVALID);
    }

    @Test
    void shouldBeExpiredWhenExpiryTimeReached() {
        final ReturnToken returnToken = ReturnTokenFixture.issued(SHIPMENT_ID, CODE, NOW);

        final ReturnTokenVerification verification = returnToken.verify(SHIPMENT_ID, digest(CODE), NOW);

        assertThat(verification).isEqualTo(ReturnTokenVerification.EXPIRED);
    }

    @Test
    void shouldConsumeTokenWhenRedeemed() {
        final ReturnToken returnToken = ReturnTokenFixture.issued();

        returnToken.redeem(SHIPMENT_ID, digest(CODE), NOW, USER_ID);

        assertThat(returnToken.getStatus()).isEqualTo(ReturnTokenStatus.CONSUMED);
        assertThat(returnToken.getConsumedAt()).isEqualTo(NOW);
        assertThat(returnToken.getRedeemedBy()).isEqualTo(USER_ID);
        assertThat(returnToken.verify(SHIPMENT_ID, digest(CODE), NOW)).isEqualTo(ReturnTokenVerification.CONSUMED);
    }

    @Test
    void shouldRejectSecondRedemption() {
        final ReturnToken returnToken = ReturnTokenFixture.issued();
        final String codeDigest = digest(CODE);
        returnToken.redeem(SHIPMENT_ID, codeDigest, NOW, USER_ID);

        assertThatThrownBy(() -> returnToken.redeem(SHIPMENT_ID, codeDigest, NOW, USER_ID))
                .isInstanceOf(ReturnTokenRedemptionException.class)
                .hasFieldOrPropertyWithValue("verification", ReturnTokenVerification.CONSUMED);
    }

    @Test
    void shouldRejectRedemptionOfExpiredToken() {
        final ReturnToken returnToken = ReturnTokenFixture.issued(SHIPMENT_ID, CODE, NOW);
        final String codeDigest = digest(CODE);

        assertThatThrownBy(() -> returnToken.redeem(SHIPMENT_ID, codeDigest, NOW, USER_ID))
                .isInstanceOf(ReturnTokenRedemptionException.class)
                .hasFieldOrPropertyWithValue("verification", ReturnTokenVerification.EXPIRED);
        assertThat(returnToken.getStatus()).isEqualTo(ReturnTokenStatus.ISSUED);
    }

    @Test
    void shouldLockTokenAfterMaxFailedAttempts() {
        final ReturnToken returnToken = ReturnTokenFixture.issued();

        for (int attempt = 0; attempt < MAX_FAILED_ATTEMPTS; attempt++) {
            returnToken.registerFailedAttempt(NOW, MAX_FAILED_ATTEMPTS);
        }

        assertThat(returnToken.getStatus()).isEqualTo(ReturnTokenStatus.LOCKED);
        assertThat(returnToken.getLockedAt()).isEqualTo(NOW);
        assertThat(returnToken.verify(SHIPMENT_ID, digest(CODE), NOW)).isEqualTo(ReturnTokenVerification.LOCKED);
    }

    @Test
    void shouldStayIssuedBelowMaxFailedAttempts() {
        final ReturnToken returnToken = ReturnTokenFixture.issued();

        returnToken.registerFailedAttempt(NOW, MAX_FAILED_ATTEMPTS);

        assertThat(returnToken.getStatus()).isEqualTo(ReturnTokenStatus.ISSUED);
        assertThat(returnToken.getFailedAttempts()).isEqualTo(1);
    }

    @Test
    void shouldBeRevokedAfterRevocation() {
        final ReturnToken returnToken = ReturnTokenFixture.issued();

        returnToken.revoke(NOW, RevocationReason.REISSUED, USER_ID);

        assertThat(returnToken.getStatus()).isEqualTo(ReturnTokenStatus.REVOKED);
        assertThat(returnToken.getRevokedAt()).isEqualTo(NOW);
        assertThat(returnToken.getRevocationReason()).isEqualTo(RevocationReason.REISSUED);
        assertThat(returnToken.getRevokedBy()).isEqualTo(USER_ID);
        assertThat(returnToken.verify(SHIPMENT_ID, digest(CODE), NOW)).isEqualTo(ReturnTokenVerification.REVOKED);
    }

    @Test
    void shouldKeepConsumedTokenConsumedWhenRevoked() {
        final ReturnToken returnToken = ReturnTokenFixture.issued();
        returnToken.redeem(SHIPMENT_ID, digest(CODE), NOW, USER_ID);

        returnToken.revoke(NOW, RevocationReason.REISSUED, USER_ID);

        assertThat(returnToken.getStatus()).isEqualTo(ReturnTokenStatus.CONSUMED);
        assertThat(returnToken.getRevokedAt()).isNull();
    }
}
