package com.warehouse.returntoken.infrastructure.adapter.secondary;

import java.time.Instant;

import org.springframework.data.jpa.repository.JpaRepository;

import com.warehouse.deliveryprotection.identificator.DeviceId;
import com.warehouse.deliveryprotection.identificator.OperatorId;
import com.warehouse.deliveryprotection.identificator.ReturnTokenLookupFailureId;
import com.warehouse.deliveryprotection.identificator.UserId;
import com.warehouse.returntoken.infrastructure.adapter.secondary.entity.ReturnTokenLookupFailureEntity;

public interface ReturnTokenLookupFailureReadRepository
        extends JpaRepository<ReturnTokenLookupFailureEntity, ReturnTokenLookupFailureId> {
    long countByUserIdAndOperatorIdAndFailedAtGreaterThanEqual(final UserId userId, final OperatorId operatorId,
                                                               final Instant since);

    long countByDeviceIdAndOperatorIdAndFailedAtGreaterThanEqual(final DeviceId deviceId, final OperatorId operatorId,
                                                                 final Instant since);
}
