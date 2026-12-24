package com.warehouse.platformadministration.application.port.secondary;

import com.warehouse.commonassets.identificator.TenantId;
import com.warehouse.platformadministration.domain.vo.DepartmentAssignmentRunView;

import java.util.List;

public interface DepartmentAssignmentRunServicePort {

    List<DepartmentAssignmentRunView> findLatest(final TenantId tenantId, final int limit);
}
