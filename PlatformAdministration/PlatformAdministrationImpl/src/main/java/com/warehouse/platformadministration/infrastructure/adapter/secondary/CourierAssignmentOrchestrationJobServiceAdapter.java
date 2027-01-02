package com.warehouse.platformadministration.infrastructure.adapter.secondary;

import com.warehouse.commonassets.identificator.TenantId;
import com.warehouse.logisticsassignment.api.DepartmentAssignmentApiService;
import com.warehouse.logisticsassignment.api.dto.AssignmentOrchestrationDto;
import com.warehouse.platformadministration.application.port.secondary.TenantJobServicePort;
import com.warehouse.platformadministration.domain.enumeration.TenantJobType;
import com.warehouse.platformadministration.domain.vo.TenantJobRun;

public class CourierAssignmentOrchestrationJobServiceAdapter implements TenantJobServicePort {

    private final DepartmentAssignmentApiService departmentAssignmentApiService;

    public CourierAssignmentOrchestrationJobServiceAdapter(final DepartmentAssignmentApiService departmentAssignmentApiService) {
        this.departmentAssignmentApiService = departmentAssignmentApiService;
    }

    @Override
    public TenantJobType jobType() {
        return TenantJobType.COURIER_ASSIGNMENT_ORCHESTRATION;
    }

    @Override
    public TenantJobRun run(final TenantId tenantId) {
        final AssignmentOrchestrationDto orchestration = departmentAssignmentApiService.orchestrate(tenantId);
        return new TenantJobRun(jobType(), true, orchestration.triggeredDepartments(),
                orchestration.configuredDepartments());
    }
}
