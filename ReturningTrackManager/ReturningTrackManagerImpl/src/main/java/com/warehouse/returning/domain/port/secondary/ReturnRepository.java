package com.warehouse.returning.domain.port.secondary;

import com.warehouse.returning.domain.vo.DepartmentId;
import com.warehouse.returning.domain.vo.OperatorId;
import com.warehouse.returning.domain.model.ReturnPackage;
import com.warehouse.returning.domain.vo.ReturnPackageId;
import com.warehouse.returning.domain.vo.ReturnPage;
import com.warehouse.returning.domain.vo.ShipmentId;

import java.util.Optional;

public interface ReturnRepository {

    ReturnPackage findForProcessing(final ReturnPackageId returnPackageId, final OperatorId operatorId);

    ReturnPackage findById(final ReturnPackageId returnPackageId, final OperatorId operatorId);

    /**
     * Unscoped lookup for internal flows only (read-model sync). Anything reachable from a request must use
     * {@link #findDetailsById(ReturnPackageId, OperatorId)}.
     */
    ReturnPackage findDetailsById(final ReturnPackageId returnPackageId);

    ReturnPackage findDetailsById(final ReturnPackageId returnPackageId, final OperatorId operatorId);

    ReturnPackage findByShipmentId(final ShipmentId shipmentId);

    Optional<ReturnPackage> findLatestByShipmentIdAndOperatorId(final ShipmentId shipmentId, final OperatorId operatorId);

    ReturnPage findByDepartmentIdAndOperatorId(
            final DepartmentId departmentId, final OperatorId operatorId, final int page, final int size);

    void createOrUpdate(final ReturnPackage returnPackage);

    boolean existsForShipment(final ShipmentId shipmentId);
}
