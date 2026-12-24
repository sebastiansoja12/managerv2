package com.warehouse.returntoken.infrastructure.adapter.secondary;

import java.time.Instant;

import org.springframework.data.jpa.repository.JpaRepository;

import com.warehouse.deliveryprotection.identificator.DeviceId;
import com.warehouse.deliveryprotection.identificator.TenantId;
import com.warehouse.deliveryprotection.identificator.ReturnTokenLookupFailureId;
import com.warehouse.deliveryprotection.identificator.UserId;
import com.warehouse.returntoken.infrastructure.adapter.secondary.entity.ReturnTokenLookupFailureEntity;

public interface ReturnTokenLookupFailureReadRepository
        extends JpaRepository<ReturnTokenLookupFailureEntity, ReturnTokenLookupFailureId> {
    long countByUserIdAndTenantIdAndFailedAtGreaterThanEqual(final UserId userId, final TenantId tenantId,
                                                               final Instant since);

    long countByDeviceIdAndTenantIdAndFailedAtGreaterThanEqual(final DeviceId deviceId, final TenantId tenantId,
                                                                 final Instant since);
}
