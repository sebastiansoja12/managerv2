package com.warehouse.logisticsdelivery.api;

import com.warehouse.commonassets.identificator.TenantId;
import com.warehouse.logisticsdelivery.api.dto.AssignmentOrchestrationDto;
import com.warehouse.logisticsdelivery.api.dto.DepartmentAssignmentRunDto;

import java.util.List;

public interface DepartmentAssignmentApiService {

    AssignmentOrchestrationDto orchestrate(final TenantId operatorId);

    int recover(final TenantId operatorId);

    int cleanup(final TenantId operatorId);

    List<DepartmentAssignmentRunDto> findLatestRuns(final TenantId operatorId, final int limit);
}
