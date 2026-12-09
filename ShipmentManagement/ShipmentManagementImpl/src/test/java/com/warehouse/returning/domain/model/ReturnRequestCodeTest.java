package com.warehouse.returning.domain.model;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;

import org.junit.jupiter.api.Test;

import com.warehouse.commonassets.enumeration.ShipmentStatus;
import com.warehouse.commonassets.identificator.DepartmentId;
import com.warehouse.commonassets.identificator.OperatorId;
import com.warehouse.commonassets.identificator.ShipmentId;
import com.warehouse.commonassets.identificator.TrackingNumber;
import com.warehouse.returning.domain.exception.ReturnRequestCodeAttemptsExceededException;
import com.warehouse.returning.domain.exception.ReturnRequestCodeExpiredException;
import com.warehouse.returning.domain.exception.ReturnRequestCodeInvalidException;
import com.warehouse.returning.domain.service.ReturnRequestCodeValueGenerator;
import com.warehouse.returning.domain.vo.ReturnRequestCodePolicy;
import com.warehouse.returning.domain.vo.ReturnRequestCodeValue;
import com.warehouse.returning.domain.vo.ReturnRequestShipment;

class ReturnRequestCodeTest {

    private static final Instant NOW = Instant.parse("2026-12-09T10:00:00Z");
    private static final ReturnRequestCodePolicy POLICY =
            new ReturnRequestCodePolicy(Duration.ofMinutes(15), 5, 3, Duration.ofMinutes(30));
    private static final ReturnRequestCodeValue CODE = new ReturnRequestCodeValue("123456");
    private static final ReturnRequestCodeValue WRONG = new ReturnRequestCodeValue("999999");

    private final ReturnRequestCodeFactory factory = new ReturnRequestCodeFactory(
            Clock.fixed(NOW, ZoneOffset.UTC), POLICY, fixedGenerator());

    @Test
    void shouldIssueCodeForRecipientEmailOnFile() {
        final ReturnRequestCode code = factory.issue(shipment(), new OperatorId(7L));

        assertThat(code.state().email()).isEqualTo("jan@x.pl");
        assertThat(code.state().operatorId()).isEqualTo(new OperatorId(7L));
        assertThat(code.state().expiresAt()).isEqualTo(NOW.plus(Duration.ofMinutes(15)));
        assertThat(code.isActive(NOW)).isTrue();
    }

    @Test
    void shouldRedeemMatchingCode() {
        final ReturnRequestCode code = factory.issue(shipment(), new OperatorId(7L));

        code.redeem(CODE, NOW.plusSeconds(60), POLICY);

        assertThat(code.state().failedAttempts()).isZero();
        assertThat(code.state().usedAt()).isEqualTo(NOW.plusSeconds(60));
        assertThat(code.isActive(NOW.plusSeconds(60))).isFalse();
    }

    @Test
    void shouldCountFailedAttemptForWrongCode() {
        final ReturnRequestCode code = factory.issue(shipment(), new OperatorId(7L));

        assertThatThrownBy(() -> code.redeem(WRONG, NOW, POLICY))
                .isInstanceOf(ReturnRequestCodeInvalidException.class);
        assertThat(code.state().failedAttempts()).isEqualTo(1);
    }

    @Test
    void shouldExpireAfterMaxFailedAttempts() {
        final ReturnRequestCode code = factory.issue(shipment(), new OperatorId(7L));
        for (int attempt = 0; attempt < 4; attempt++) {
            assertThatThrownBy(() -> code.redeem(WRONG, NOW, POLICY))
                    .isInstanceOf(ReturnRequestCodeInvalidException.class);
        }

        assertThatThrownBy(() -> code.redeem(WRONG, NOW, POLICY))
                .isInstanceOf(ReturnRequestCodeAttemptsExceededException.class);
        assertThat(code.isActive(NOW)).isFalse();
        assertThatThrownBy(() -> code.redeem(CODE, NOW, POLICY))
                .isInstanceOf(ReturnRequestCodeExpiredException.class);
    }

    @Test
    void shouldRejectCodeAfterExpiry() {
        final ReturnRequestCode code = factory.issue(shipment(), new OperatorId(7L));

        assertThatThrownBy(() -> code.redeem(CODE, NOW.plus(Duration.ofMinutes(15)), POLICY))
                .isInstanceOf(ReturnRequestCodeExpiredException.class);
    }

    @Test
    void shouldRejectReusedCode() {
        final ReturnRequestCode code = factory.issue(shipment(), new OperatorId(7L));
        code.redeem(CODE, NOW, POLICY);

        assertThatThrownBy(() -> code.redeem(CODE, NOW, POLICY))
                .isInstanceOf(ReturnRequestCodeExpiredException.class);
    }

    @Test
    void shouldDeactivateRevokedCode() {
        final ReturnRequestCode code = factory.issue(shipment(), new OperatorId(7L));

        code.revoke(NOW);

        assertThat(code.isActive(NOW)).isFalse();
    }

    @Test
    void shouldRestorePersistedState() {
        final ReturnRequestCode issued = factory.issue(shipment(), new OperatorId(7L));

        assertThat(ReturnRequestCode.rehydrate(issued.state()).state()).isEqualTo(issued.state());
    }

    private static ReturnRequestShipment shipment() {
        return new ReturnRequestShipment(new ShipmentId(5L), new TrackingNumber("MGR-RET-1"),
                ShipmentStatus.DELIVERY, "jan@x.pl", "Jan", "PL", new DepartmentId(3L));
    }

    private static ReturnRequestCodeValueGenerator fixedGenerator() {
        return new ReturnRequestCodeValueGenerator() {
            @Override
            public ReturnRequestCodeValue generate() {
                return CODE;
            }
        };
    }
}
