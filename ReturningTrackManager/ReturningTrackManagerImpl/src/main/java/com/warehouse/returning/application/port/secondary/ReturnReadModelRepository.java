package com.warehouse.returning.application.port.secondary;

import com.warehouse.returning.domain.vo.DepartmentId;
import com.warehouse.returning.domain.vo.TenantId;
import com.warehouse.returning.domain.vo.ReturnPackageSnapshot;
import com.warehouse.returning.domain.vo.ReturnPage;

public interface ReturnReadModelRepository {

    void sync(final ReturnPackageSnapshot snapshot);

    ReturnPage findByDepartmentIdAndTenantId(final DepartmentId departmentId, final TenantId tenantId,
                                               final int page, final int size);
}
