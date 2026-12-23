package com.warehouse.returning.application.port.primary;

import java.util.Optional;

import com.warehouse.returning.domain.vo.DepartmentId;
import com.warehouse.returning.domain.vo.TenantId;
import com.warehouse.returning.domain.model.ReturnPackage;
import com.warehouse.returning.domain.model.ReturnRequest;
import com.warehouse.returning.domain.vo.*;

public interface ReturnPort {
    ReturnResponse process(final ReturnRequest request);

    void changeReasonCode(final ChangeReasonCodeRequest request, final TenantId tenantId);

    void assign(final ReturnPackageId returnPackageId, final UserId assignee, final TenantId tenantId);

    void startProcessing(final ReturnPackageId returnPackageId, final TenantId tenantId);

    void complete(final ReturnPackageId returnPackageId, final TenantId tenantId);

    ReturnPackage getReturn(final ReturnPackageId returnId, final TenantId tenantId);

    Optional<ReturnPackage> findLatestReturn(final ShipmentId shipmentId, final TenantId tenantId);

    ReturnPage getReturns(final DepartmentId departmentId, final TenantId tenantId, final int page, final int size);

    ReturnTokenValidation validateReturnToken(final ProcessId processId, final ShipmentId shipmentId,
                                              final ReturnToken returnToken);

    ReturnLookupResult lookup(final ReturnLookupQuery query);

    void authorize(final ShipmentId shipmentId, final TenantId tenantId);

    void delete(final ReturnPackageId returnPackageId, final TenantId tenantId);
}
