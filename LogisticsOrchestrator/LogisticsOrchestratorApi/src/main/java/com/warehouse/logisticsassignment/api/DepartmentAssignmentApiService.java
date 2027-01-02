package com.warehouse.logisticsassignment.api;

import com.warehouse.commonassets.identificator.TenantId;
import com.warehouse.logisticsassignment.api.dto.AssignmentOrchestrationDto;
import com.warehouse.logisticsassignment.api.dto.DepartmentAssignmentRunDto;

import java.util.List;

public interface DepartmentAssignmentApiService {

    AssignmentOrchestrationDto orchestrate(final TenantId tenantId);

    int recover(final TenantId tenantId);

    int cleanup(final TenantId tenantId);

    List<DepartmentAssignmentRunDto> findLatestRuns(final TenantId tenantId, final int limit);
}
