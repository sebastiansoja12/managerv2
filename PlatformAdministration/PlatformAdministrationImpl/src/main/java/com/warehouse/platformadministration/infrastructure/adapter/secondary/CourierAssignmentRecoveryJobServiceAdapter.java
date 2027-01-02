package com.warehouse.platformadministration.infrastructure.adapter.secondary;

import com.warehouse.commonassets.identificator.TenantId;
import com.warehouse.logisticsassignment.api.DepartmentAssignmentApiService;
import com.warehouse.platformadministration.application.port.secondary.TenantJobServicePort;
import com.warehouse.platformadministration.domain.enumeration.TenantJobType;
import com.warehouse.platformadministration.domain.vo.TenantJobRun;

public class CourierAssignmentRecoveryJobServiceAdapter implements TenantJobServicePort {

    private final DepartmentAssignmentApiService departmentAssignmentApiService;

    public CourierAssignmentRecoveryJobServiceAdapter(final DepartmentAssignmentApiService departmentAssignmentApiService) {
        this.departmentAssignmentApiService = departmentAssignmentApiService;
    }

    @Override
    public TenantJobType jobType() {
        return TenantJobType.COURIER_ASSIGNMENT_RECOVERY;
    }

    @Override
    public TenantJobRun run(final TenantId tenantId) {
        return new TenantJobRun(jobType(), true, departmentAssignmentApiService.recover(tenantId), null);
    }
}
