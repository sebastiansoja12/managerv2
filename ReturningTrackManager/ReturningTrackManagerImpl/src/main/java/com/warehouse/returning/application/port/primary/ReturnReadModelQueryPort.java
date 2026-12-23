package com.warehouse.returning.application.port.primary;

import com.warehouse.returning.domain.vo.DepartmentId;
import com.warehouse.returning.domain.vo.TenantId;
import com.warehouse.returning.domain.vo.ReturnPage;

public interface ReturnReadModelQueryPort {

    ReturnPage getReturns(final DepartmentId departmentId, final TenantId tenantId, final int page,
                          final int size);
}
