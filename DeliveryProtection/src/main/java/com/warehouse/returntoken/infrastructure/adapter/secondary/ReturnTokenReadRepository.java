package com.warehouse.returntoken.infrastructure.adapter.secondary;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.warehouse.deliveryprotection.identificator.DepartmentId;
import com.warehouse.deliveryprotection.identificator.TenantId;
import com.warehouse.deliveryprotection.identificator.ShipmentId;
import com.warehouse.returntoken.domain.enumeration.ReturnTokenStatus;
import com.warehouse.returntoken.infrastructure.adapter.secondary.entity.ReturnTokenEntity;
import com.warehouse.deliveryprotection.identificator.ReturnTokenId;

public interface ReturnTokenReadRepository extends JpaRepository<ReturnTokenEntity, ReturnTokenId> {
    Optional<ReturnTokenEntity> findByShipmentIdAndStatusAndTenantId(final ShipmentId shipmentId,
                                                                       final ReturnTokenStatus status,
                                                                       final TenantId tenantId);

    Optional<ReturnTokenEntity> findFirstByShipmentIdAndTenantIdOrderByCreatedAtDesc(final ShipmentId shipmentId,
                                                                                       final TenantId tenantId);

    boolean existsByDepartmentIdAndTokenDigestAndStatusAndTenantId(final DepartmentId departmentId,
                                                                     final String tokenDigest,
                                                                     final ReturnTokenStatus status,
                                                                     final TenantId tenantId);

    Optional<ReturnTokenEntity> findFirstByDepartmentIdAndTokenDigestAndStatusAndTenantIdOrderByConsumedAtDesc(
            final DepartmentId departmentId, final String tokenDigest, final ReturnTokenStatus status,
            final TenantId tenantId);
}
