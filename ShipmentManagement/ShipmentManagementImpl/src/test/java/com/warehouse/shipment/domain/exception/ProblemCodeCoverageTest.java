package com.warehouse.shipment.domain.exception;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import com.warehouse.commonassets.exception.ProblemCode;
import com.warehouse.shipment.domain.exception.enumeration.ErrorCode;
import com.warehouse.tracking.domain.exception.TrackingErrorCode;

class ProblemCodeCoverageTest {

    @ParameterizedTest
    @EnumSource(ErrorCode.class)
    void shouldHaveProblemCodeForEveryShipmentErrorCode(final ErrorCode errorCode) {
        assertThat(ProblemCode.fromName(errorCode.name(), null)).isNotNull();
    }

    @ParameterizedTest
    @EnumSource(TrackingErrorCode.class)
    void shouldHaveProblemCodeForEveryTrackingErrorCode(final TrackingErrorCode errorCode) {
        assertThat(ProblemCode.fromName(errorCode.name(), null)).isNotNull();
    }
}
