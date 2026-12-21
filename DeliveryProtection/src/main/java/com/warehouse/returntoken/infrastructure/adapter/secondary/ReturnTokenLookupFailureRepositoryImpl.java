package com.warehouse.returntoken.infrastructure.adapter.secondary;

import java.time.Instant;

import com.warehouse.deliveryprotection.identificator.DeviceId;
import com.warehouse.deliveryprotection.identificator.OperatorId;
import com.warehouse.deliveryprotection.identificator.ReturnTokenLookupFailureId;
import com.warehouse.deliveryprotection.identificator.UserId;
import com.warehouse.returntoken.application.port.secondary.ReturnTokenLookupFailureRepository;
import com.warehouse.returntoken.infrastructure.adapter.secondary.entity.ReturnTokenLookupFailureEntity;

public class ReturnTokenLookupFailureRepositoryImpl implements ReturnTokenLookupFailureRepository {

    private final ReturnTokenLookupFailureReadRepository repository;

    public ReturnTokenLookupFailureRepositoryImpl(final ReturnTokenLookupFailureReadRepository repository) {
        this.repository = repository;
    }

    @Override
    public long countByUserSince(final UserId userId, final OperatorId operatorId, final Instant since) {
        return repository.countByUserIdAndOperatorIdAndFailedAtGreaterThanEqual(userId, operatorId, since);
    }

    @Override
    public long countByDeviceSince(final DeviceId deviceId, final OperatorId operatorId, final Instant since) {
        return repository.countByDeviceIdAndOperatorIdAndFailedAtGreaterThanEqual(deviceId, operatorId, since);
    }

    @Override
    public void record(final UserId userId, final DeviceId deviceId, final OperatorId operatorId,
                       final Instant failedAt) {
        repository.save(new ReturnTokenLookupFailureEntity(ReturnTokenLookupFailureId.nextId(), userId, deviceId,
                operatorId, failedAt));
    }
}
