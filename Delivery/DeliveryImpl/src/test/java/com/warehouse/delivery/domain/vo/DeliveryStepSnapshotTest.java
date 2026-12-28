package com.warehouse.delivery.domain.vo;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.LocalDateTime;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import com.warehouse.commonassets.enumeration.delivery.DeliveryAttemptResult;
import com.warehouse.commonassets.enumeration.delivery.DeliveryLocationType;
import com.warehouse.commonassets.enumeration.delivery.DeliveryStepStatus;
import com.warehouse.commonassets.identificator.DeliveryStepId;
import com.warehouse.commonassets.identificator.PickupPointId;

class DeliveryStepSnapshotTest {

    private static final DeliveryLocation LOCATION = new DeliveryLocation(DeliveryLocationType.RECIPIENT, null, null);

    @Test
    void shouldRequireAttemptResultOnlyForFailedAttempt() {
        assertThatThrownBy(() -> step(DeliveryStepStatus.ATTEMPT_FAILED, LOCATION, null))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> step(DeliveryStepStatus.ACCEPTED, LOCATION, DeliveryAttemptResult.REJECTED))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void shouldAllowMissingLocationOnlyForHistoricalStep() {
        assertThat(step(DeliveryStepStatus.UNKNOWN, null, null).location()).isNull();
        assertThatThrownBy(() -> step(DeliveryStepStatus.ACCEPTED, null, null))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @ParameterizedTest
    @EnumSource(DeliveryLocationType.class)
    void shouldRequirePickupPointOnlyForPickupPointAndLocker(final DeliveryLocationType type) {
        final boolean pointRequired = type == DeliveryLocationType.PICKUP_POINT || type == DeliveryLocationType.LOCKER;
        final PickupPointId invalid = pointRequired ? null : new PickupPointId(UUID.randomUUID());

        assertThatThrownBy(() -> new DeliveryLocation(type, null, invalid))
                .isInstanceOf(IllegalArgumentException.class);
    }

    private static DeliveryStepSnapshot step(final DeliveryStepStatus status, final DeliveryLocation location,
                                             final DeliveryAttemptResult attemptResult) {
        return new DeliveryStepSnapshot(DeliveryStepId.generate(), 1, status, location, attemptResult,
                LocalDateTime.of(2026, 12, 28, 8, 0), null, null, null, null, null);
    }
}
