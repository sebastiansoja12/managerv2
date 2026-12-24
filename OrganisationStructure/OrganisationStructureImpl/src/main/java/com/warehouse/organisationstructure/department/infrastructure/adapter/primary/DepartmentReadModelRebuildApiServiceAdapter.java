package com.warehouse.organisationstructure.department.infrastructure.adapter.primary;

import java.time.LocalDate;

import org.springframework.stereotype.Service;

import com.warehouse.commonassets.context.TenantContext;
import com.warehouse.commonassets.identificator.TenantId;
import com.warehouse.organisationstructure.department.api.DepartmentReadModelRebuildApiService;
import com.warehouse.organisationstructure.department.domain.service.DepartmentSyncService;

@Service
public class DepartmentReadModelRebuildApiServiceAdapter implements DepartmentReadModelRebuildApiService {

    private final DepartmentSyncService departmentSyncService;
    private final TenantContext tenantContext;

    public DepartmentReadModelRebuildApiServiceAdapter(final DepartmentSyncService departmentSyncService,
                                                       final TenantContext tenantContext) {
        this.departmentSyncService = departmentSyncService;
        this.tenantContext = tenantContext;
    }

    @Override
    public int rebuildReadModels(final Long tenantId,
                                 final LocalDate dateFrom,
                                 final LocalDate dateTo) {
        return this.tenantContext.runAs(TenantId.of(tenantId), this.departmentSyncService::syncReadModels);
    }
}
