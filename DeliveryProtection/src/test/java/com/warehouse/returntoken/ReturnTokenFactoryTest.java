package com.warehouse.returntoken;

import static com.warehouse.returntoken.ReturnTokenFixture.CODE_HASHER;
import static com.warehouse.returntoken.ReturnTokenFixture.DEPARTMENT_ID;
import static com.warehouse.returntoken.ReturnTokenFixture.LIFETIME;
import static com.warehouse.returntoken.ReturnTokenFixture.NOW;
import static com.warehouse.returntoken.ReturnTokenFixture.OPERATOR_ID;
import static com.warehouse.returntoken.ReturnTokenFixture.SHIPMENT_ID;
import static com.warehouse.returntoken.ReturnTokenFixture.USER_ID;
import static org.assertj.core.api.Assertions.assertThat;

import java.time.Clock;
import java.time.ZoneOffset;

import org.junit.jupiter.api.Test;

import com.warehouse.returntoken.domain.enumeration.ReturnTokenStatus;
import com.warehouse.returntoken.domain.model.ReturnToken;
import com.warehouse.returntoken.domain.service.ReturnTokenCodeGenerator;
import com.warehouse.returntoken.domain.model.ReturnTokenFactory;
import com.warehouse.returntoken.domain.vo.IssuedReturnToken;

class ReturnTokenFactoryTest {

    private final ReturnTokenFactory returnTokenFactory = new ReturnTokenFactory(
            Clock.fixed(NOW, ZoneOffset.UTC), LIFETIME, new ReturnTokenCodeGenerator(), CODE_HASHER);

    @Test
    void shouldIssueTokenWithDigestOfReturnedCode() {
        final IssuedReturnToken issuedReturnToken = returnTokenFactory.create(SHIPMENT_ID, DEPARTMENT_ID,
                OPERATOR_ID, USER_ID);

        final ReturnToken returnToken = issuedReturnToken.returnToken();
        assertThat(issuedReturnToken.code().value()).matches("\\d{6}");
        assertThat(returnToken.getTokenDigest()).isEqualTo(CODE_HASHER.hash(issuedReturnToken.code()));
        assertThat(returnToken.getShipmentId()).isEqualTo(SHIPMENT_ID);
        assertThat(returnToken.getDepartmentId()).isEqualTo(DEPARTMENT_ID);
        assertThat(returnToken.getOperatorId()).isEqualTo(OPERATOR_ID);
        assertThat(returnToken.getIssuedBy()).isEqualTo(USER_ID);
        assertThat(returnToken.getStatus()).isEqualTo(ReturnTokenStatus.ISSUED);
        assertThat(returnToken.getFailedAttempts()).isZero();
        assertThat(returnToken.getCreatedAt()).isEqualTo(NOW);
        assertThat(returnToken.getExpiresAt()).isEqualTo(NOW.plus(LIFETIME));
    }
}
