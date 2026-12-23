package com.warehouse.platformadministration.infrastructure.adapter.secondary;

import com.warehouse.commonassets.identificator.TenantId;
import com.warehouse.organisationstructure.department.api.DepartmentApiService;
import com.warehouse.platformadministration.application.port.secondary.TenantJobServicePort;
import com.warehouse.platformadministration.domain.enumeration.TenantJobType;
import com.warehouse.platformadministration.domain.vo.TenantJobRun;
import com.warehouse.platformadministration.domain.vo.TenantScope;

public class InactiveDepartmentArchiveJobServiceAdapter implements TenantJobServicePort {

    private final DepartmentApiService departmentApiService;

    private final TenantScopeExecutor tenantScopeExecutor;

    public InactiveDepartmentArchiveJobServiceAdapter(final DepartmentApiService departmentApiService,
                                                      final TenantScopeExecutor tenantScopeExecutor) {
        this.departmentApiService = departmentApiService;
        this.tenantScopeExecutor = tenantScopeExecutor;
    }

    @Override
    public TenantJobType jobType() {
        return TenantJobType.INACTIVE_DEPARTMENT_ARCHIVE;
    }

    @Override
    public TenantJobRun run(final TenantId tenantId) {
        final int archived = tenantScopeExecutor.execute(new TenantScope(tenantId, null),
                departmentApiService::archiveInactiveDepartments);
        return new TenantJobRun(jobType(), false, archived, null);
    }
}
