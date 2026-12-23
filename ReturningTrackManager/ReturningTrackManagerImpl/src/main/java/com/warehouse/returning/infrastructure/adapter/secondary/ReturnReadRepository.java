package com.warehouse.returning.infrastructure.adapter.secondary;

import com.warehouse.returning.infrastructure.adapter.secondary.entity.identificator.DepartmentId;
import com.warehouse.returning.infrastructure.adapter.secondary.entity.identificator.TenantId;
import com.warehouse.returning.infrastructure.adapter.secondary.entity.ReturnPackageEntity;
import com.warehouse.returning.infrastructure.adapter.secondary.entity.identificator.ReturnId;
import com.warehouse.returning.infrastructure.adapter.secondary.entity.identificator.ShipmentId;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.repository.Lock;
import jakarta.persistence.LockModeType;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ReturnReadRepository extends JpaRepository<ReturnPackageEntity, ReturnId> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT r FROM ReturnPackageEntity r WHERE r.returnId = :returnId AND r.tenantId = :tenantId")
    Optional<ReturnPackageEntity> findForProcessing(@Param("returnId") final ReturnId returnId,
                                                    @Param("tenantId") final TenantId tenantId);


    @Query("SELECT r FROM ReturnPackageEntity r WHERE r.shipmentId = :shipmentId AND r.returnStatus <> 'CANCELLED'")
    Optional<ReturnPackageEntity> findByShipmentId(@Param("shipmentId") final ShipmentId shipmentId);

    @Query("SELECT r FROM ReturnPackageEntity r WHERE r.returnId = :returnId AND r.returnStatus <> 'CANCELLED'")
    Optional<ReturnPackageEntity> findById(@Param("returnId") final ReturnId returnId);

    @Query("SELECT r FROM ReturnPackageEntity r WHERE r.returnId = :returnId AND r.returnStatus <> 'CANCELLED' "
            + "AND r.tenantId = :tenantId")
    Optional<ReturnPackageEntity> findActiveByIdAndTenantId(@Param("returnId") final ReturnId returnId,
                                                              @Param("tenantId") final TenantId tenantId);

    @Query("SELECT r FROM ReturnPackageEntity r WHERE r.returnId = :returnId")
    Optional<ReturnPackageEntity> findDetailsById(@Param("returnId") final ReturnId returnId);

    @Query("SELECT r FROM ReturnPackageEntity r WHERE r.returnId = :returnId AND r.tenantId = :tenantId")
    Optional<ReturnPackageEntity> findDetailsByIdAndTenantId(@Param("returnId") final ReturnId returnId,
                                                               @Param("tenantId") final TenantId tenantId);

    @Query("SELECT r FROM ReturnPackageEntity r "
            + "WHERE r.shipmentId = :shipmentId AND r.tenantId = :tenantId "
            + "ORDER BY r.createdAt DESC, r.returnId.value DESC")
    List<ReturnPackageEntity> findLatestByShipmentIdAndTenantId(
            @Param("shipmentId") final ShipmentId shipmentId,
            @Param("tenantId") final TenantId tenantId,
            final Pageable pageable);

    @Query("SELECT r FROM ReturnPackageEntity r "
            + "WHERE r.returnShipmentId = :returnShipmentId AND r.tenantId = :tenantId "
            + "ORDER BY r.createdAt DESC, r.returnId.value DESC")
    List<ReturnPackageEntity> findLatestByReturnShipmentIdAndTenantId(
            @Param("returnShipmentId") final ShipmentId returnShipmentId,
            @Param("tenantId") final TenantId tenantId,
            final Pageable pageable);

    @Query("SELECT r FROM ReturnPackageEntity r "
            + "WHERE r.assignedDepartmentId = :departmentId AND r.tenantId = :tenantId")
    Page<ReturnPackageEntity> findByDepartmentIdAndTenantId(
            @Param("departmentId") final DepartmentId departmentId,
            @Param("tenantId") final TenantId tenantId,
            final Pageable pageable);

}
