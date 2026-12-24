package com.warehouse.returning.domain.port.secondary;

import com.warehouse.returning.domain.vo.DepartmentId;
import com.warehouse.returning.domain.vo.TenantId;
import com.warehouse.returning.domain.model.ReturnPackage;
import com.warehouse.returning.domain.vo.ReturnPackageId;
import com.warehouse.returning.domain.vo.ReturnPage;
import com.warehouse.returning.domain.vo.ShipmentId;

import java.util.Optional;

public interface ReturnRepository {

    ReturnPackage findForProcessing(final ReturnPackageId returnPackageId, final TenantId tenantId);

    ReturnPackage findById(final ReturnPackageId returnPackageId, final TenantId tenantId);

    ReturnPackage findDetailsById(final ReturnPackageId returnPackageId);

    ReturnPackage findDetailsById(final ReturnPackageId returnPackageId, final TenantId tenantId);

    ReturnPackage findByShipmentId(final ShipmentId shipmentId);

    Optional<ReturnPackage> findLatestByShipmentIdAndTenantId(final ShipmentId shipmentId, final TenantId tenantId);

    Optional<ReturnPackage> findLatestByReturnShipmentIdAndTenantId(final ShipmentId returnShipmentId, final TenantId tenantId);

    ReturnPage findByDepartmentIdAndTenantId(
            final DepartmentId departmentId, final TenantId tenantId, final int page, final int size);

    void createOrUpdate(final ReturnPackage returnPackage);

    boolean existsForShipment(final ShipmentId shipmentId);
}
