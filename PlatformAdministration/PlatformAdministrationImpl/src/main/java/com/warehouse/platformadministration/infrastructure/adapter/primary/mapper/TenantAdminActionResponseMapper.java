package com.warehouse.platformadministration.infrastructure.adapter.primary.mapper;

import com.warehouse.platformadministration.domain.vo.DepartmentAssignmentRunView;
import com.warehouse.platformadministration.domain.vo.TenantJobRun;
import com.warehouse.platformadministration.infrastructure.adapter.primary.api.DepartmentAssignmentRunResponse;
import com.warehouse.platformadministration.infrastructure.adapter.primary.api.TenantJobRunResponse;

public final class TenantAdminActionResponseMapper {

    private TenantAdminActionResponseMapper() {
    }

    public static TenantJobRunResponse toResponse(final TenantJobRun run) {
        return new TenantJobRunResponse(run.jobType().name(), run.asynchronous(), run.affected(), run.total());
    }

    public static DepartmentAssignmentRunResponse toResponse(final DepartmentAssignmentRunView run) {
        return new DepartmentAssignmentRunResponse(run.runId().value(), run.departmentId().getValue(), run.windowFrom(),
                run.windowTo(), run.backlogFrom(), run.status(), run.retries(), run.watermark(), run.discovered(),
                run.eligible(), run.assigned(), run.noCourier(), run.skippedNotAtDepartment(), run.skippedConcurrent(),
                run.batches(), run.error(), run.createdAt(), run.updatedAt());
    }
}
