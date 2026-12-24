package com.warehouse.platformadministration.application.port.primary;

import com.warehouse.commonassets.identificator.TenantId;
import com.warehouse.platformadministration.domain.enumeration.TenantJobType;
import com.warehouse.platformadministration.domain.vo.DepartmentAssignmentRunView;
import com.warehouse.platformadministration.domain.vo.TenantJobRun;

import java.util.List;

public interface TenantAdminActionPort {

    List<TenantJobType> jobTypes();

    TenantJobRun runJob(final TenantId tenantId, final TenantJobType jobType);

    List<DepartmentAssignmentRunView> findCourierAssignmentRuns(final TenantId tenantId);
}
