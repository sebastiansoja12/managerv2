package com.warehouse.returntoken.application.port.secondary;

import java.time.Instant;

import com.warehouse.deliveryprotection.identificator.DeviceId;
import com.warehouse.deliveryprotection.identificator.OperatorId;
import com.warehouse.deliveryprotection.identificator.UserId;

public interface ReturnTokenLookupFailureRepository {
    long countByUserSince(final UserId userId, final OperatorId operatorId, final Instant since);

    long countByDeviceSince(final DeviceId deviceId, final OperatorId operatorId, final Instant since);

    void record(final UserId userId, final DeviceId deviceId, final OperatorId operatorId, final Instant failedAt);
}
