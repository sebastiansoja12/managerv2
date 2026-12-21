package com.warehouse.returntoken;

import static com.warehouse.returntoken.ReturnTokenFixture.CODE_HASHER;
import static com.warehouse.returntoken.ReturnTokenFixture.DEPARTMENT_ID;
import static com.warehouse.returntoken.ReturnTokenFixture.LIFETIME;
import static com.warehouse.returntoken.ReturnTokenFixture.NOW;
import static com.warehouse.returntoken.ReturnTokenFixture.OPERATOR_ID;
import static com.warehouse.returntoken.ReturnTokenFixture.SHIPMENT_ID;
import static com.warehouse.returntoken.ReturnTokenFixture.USER_ID;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.Clock;
import java.time.ZoneOffset;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

import org.junit.jupiter.api.Test;

import com.warehouse.returntoken.domain.enumeration.ReturnTokenStatus;
import com.warehouse.returntoken.domain.exception.ReturnTokenCodeExhaustedException;
import com.warehouse.returntoken.domain.model.ReturnToken;
import com.warehouse.returntoken.domain.service.ReturnTokenCodeGenerator;
import com.warehouse.returntoken.domain.model.ReturnTokenFactory;
import com.warehouse.returntoken.domain.vo.IssuedReturnToken;
import com.warehouse.returntoken.domain.vo.ReturnTokenCode;

class ReturnTokenFactoryTest {

    private final ReturnTokenFactory returnTokenFactory = new ReturnTokenFactory(
            Clock.fixed(NOW, ZoneOffset.UTC), LIFETIME, new ReturnTokenCodeGenerator(), CODE_HASHER);

    @Test
    void shouldIssueTokenWithDigestOfReturnedCode() {
        final IssuedReturnToken issuedReturnToken = returnTokenFactory.create(SHIPMENT_ID, DEPARTMENT_ID,
                OPERATOR_ID, USER_ID, digest -> false);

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

    @Test
    void shouldDrawAgainWhenDigestTakenInDepartment() {
        final ReturnTokenFactory factory = factoryDrawing("111111", "222222");
        final String takenDigest = CODE_HASHER.hash(new ReturnTokenCode("111111"));

        final IssuedReturnToken issued = factory.create(SHIPMENT_ID, DEPARTMENT_ID, OPERATOR_ID, USER_ID,
                takenDigest::equals);

        assertThat(issued.code().value()).isEqualTo("222222");
    }

    @Test
    void shouldFailAfterTenTakenDraws() {
        final AtomicInteger draws = new AtomicInteger();
        final ReturnTokenFactory factory = new ReturnTokenFactory(Clock.fixed(NOW, ZoneOffset.UTC), LIFETIME,
                new ReturnTokenCodeGenerator() {
                    @Override
                    public ReturnTokenCode generate() {
                        draws.incrementAndGet();
                        return new ReturnTokenCode("111111");
                    }
                }, CODE_HASHER);

        assertThatThrownBy(() -> factory.create(SHIPMENT_ID, DEPARTMENT_ID, OPERATOR_ID, USER_ID, digest -> true))
                .isInstanceOf(ReturnTokenCodeExhaustedException.class);
        assertThat(draws.get()).isEqualTo(10);
    }

    private ReturnTokenFactory factoryDrawing(final String... codes) {
        final Deque<String> remainingCodes = new ArrayDeque<>(List.of(codes));
        return new ReturnTokenFactory(Clock.fixed(NOW, ZoneOffset.UTC), LIFETIME, new ReturnTokenCodeGenerator() {
            @Override
            public ReturnTokenCode generate() {
                return new ReturnTokenCode(remainingCodes.poll());
            }
        }, CODE_HASHER);
    }
}
