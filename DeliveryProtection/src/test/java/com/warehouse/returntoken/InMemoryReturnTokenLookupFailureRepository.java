package com.warehouse.returntoken;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import com.warehouse.deliveryprotection.identificator.DeviceId;
import com.warehouse.deliveryprotection.identificator.OperatorId;
import com.warehouse.deliveryprotection.identificator.UserId;
import com.warehouse.returntoken.application.port.secondary.ReturnTokenLookupFailureRepository;

class InMemoryReturnTokenLookupFailureRepository implements ReturnTokenLookupFailureRepository {

    record Failure(UserId userId, DeviceId deviceId, OperatorId operatorId, Instant failedAt) {
    }

    private final List<Failure> failures = new ArrayList<>();

    @Override
    public long countByUserSince(final UserId userId, final OperatorId operatorId, final Instant since) {
        return failures.stream()
                .filter(failure -> failure.userId().equals(userId))
                .filter(failure -> failure.operatorId().equals(operatorId))
                .filter(failure -> !failure.failedAt().isBefore(since))
                .count();
    }

    @Override
    public long countByDeviceSince(final DeviceId deviceId, final OperatorId operatorId, final Instant since) {
        return failures.stream()
                .filter(failure -> Objects.equals(failure.deviceId(), deviceId))
                .filter(failure -> failure.operatorId().equals(operatorId))
                .filter(failure -> !failure.failedAt().isBefore(since))
                .count();
    }

    @Override
    public void record(final UserId userId, final DeviceId deviceId, final OperatorId operatorId,
                       final Instant failedAt) {
        failures.add(new Failure(userId, deviceId, operatorId, failedAt));
    }

    List<Failure> all() {
        return failures;
    }
}
