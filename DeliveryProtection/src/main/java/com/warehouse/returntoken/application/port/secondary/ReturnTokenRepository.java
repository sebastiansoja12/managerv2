package com.warehouse.returntoken.application.port.secondary;

import java.util.Optional;

import com.warehouse.deliveryprotection.identificator.DepartmentId;
import com.warehouse.deliveryprotection.identificator.TenantId;
import com.warehouse.deliveryprotection.identificator.ShipmentId;
import com.warehouse.returntoken.domain.model.ReturnToken;

public interface ReturnTokenRepository {
    Optional<ReturnToken> findActiveByShipmentId(final ShipmentId shipmentId, final TenantId tenantId);

    Optional<ReturnToken> findLatestByShipmentId(final ShipmentId shipmentId, final TenantId tenantId);

    boolean existsActiveByDigest(final DepartmentId departmentId, final String tokenDigest,
                                 final TenantId tenantId);

    Optional<ReturnToken> findActiveByDigest(final DepartmentId departmentId, final String tokenDigest,
                                             final TenantId tenantId);

    Optional<ReturnToken> findLatestRedeemedByDigest(final DepartmentId departmentId, final String tokenDigest,
                                                     final TenantId tenantId);

    void createOrUpdate(final ReturnToken returnToken);
}
