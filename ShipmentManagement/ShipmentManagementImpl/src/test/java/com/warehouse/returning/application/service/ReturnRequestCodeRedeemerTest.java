package com.warehouse.returning.application.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Optional;

import org.junit.jupiter.api.Test;

import com.warehouse.commonassets.enumeration.ShipmentStatus;
import com.warehouse.commonassets.identificator.DepartmentId;
import com.warehouse.commonassets.identificator.OperatorId;
import com.warehouse.commonassets.identificator.ShipmentId;
import com.warehouse.commonassets.identificator.TrackingNumber;
import com.warehouse.returning.application.port.secondary.ReturnRequestCodeRepository;
import com.warehouse.returning.domain.exception.ReturnRequestCodeExpiredException;
import com.warehouse.returning.domain.exception.ReturnRequestCodeInvalidException;
import com.warehouse.returning.domain.model.ReturnRequestCode;
import com.warehouse.returning.domain.model.ReturnRequestCodeFactory;
import com.warehouse.returning.domain.service.ReturnRequestCodeValueGenerator;
import com.warehouse.returning.domain.vo.ReturnRequestCodePolicy;
import com.warehouse.returning.domain.vo.ReturnRequestCodeValue;
import com.warehouse.returning.domain.vo.ReturnRequestShipment;

class ReturnRequestCodeRedeemerTest {

    private static final Instant NOW = Instant.parse("2026-12-09T10:00:00Z");
    private static final ShipmentId SHIPMENT_ID = new ShipmentId(5L);
    private static final ReturnRequestCodeValue CODE = new ReturnRequestCodeValue("123456");
    private static final ReturnRequestCodePolicy POLICY =
            new ReturnRequestCodePolicy(Duration.ofMinutes(15), 5, 3, Duration.ofMinutes(30));

    private final ReturnRequestCodeRepository codes = mock(ReturnRequestCodeRepository.class);
    private final ReturnRequestCodeFactory factory = new ReturnRequestCodeFactory(Clock.fixed(NOW, ZoneOffset.UTC),
            POLICY, new ReturnRequestCodeValueGenerator() {
                @Override
                public ReturnRequestCodeValue generate() {
                    return CODE;
                }
            });
    private final ReturnRequestCodeRedeemer redeemer = new ReturnRequestCodeRedeemer(codes, POLICY);
    private final ReturnRequestCode code = factory.issue(new ReturnRequestShipment(SHIPMENT_ID,
            new TrackingNumber("MGR-RET-1"), ShipmentStatus.DELIVERY, "jan@x.pl", "Jan", "PL",
            new DepartmentId(3L)), new OperatorId(7L));

    @Test
    void shouldSaveRedeemedCode() {
        when(codes.findActive(SHIPMENT_ID, NOW)).thenReturn(Optional.of(code));

        redeemer.redeem(SHIPMENT_ID, CODE, NOW);

        assertThat(code.isActive(NOW)).isFalse();
        verify(codes).save(code);
    }

    @Test
    void shouldSaveFailedAttemptBeforeRejectingWrongCode() {
        when(codes.findActive(SHIPMENT_ID, NOW)).thenReturn(Optional.of(code));

        assertThatThrownBy(() -> redeemer.redeem(SHIPMENT_ID, new ReturnRequestCodeValue("000000"), NOW))
                .isInstanceOf(ReturnRequestCodeInvalidException.class);

        assertThat(code.state().failedAttempts()).isEqualTo(1);
        verify(codes).save(code);
    }

    @Test
    void shouldRejectWhenThereIsNoActiveCode() {
        when(codes.findActive(SHIPMENT_ID, NOW)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> redeemer.redeem(SHIPMENT_ID, CODE, NOW))
                .isInstanceOf(ReturnRequestCodeExpiredException.class);

        verify(codes, never()).save(any());
    }
}
