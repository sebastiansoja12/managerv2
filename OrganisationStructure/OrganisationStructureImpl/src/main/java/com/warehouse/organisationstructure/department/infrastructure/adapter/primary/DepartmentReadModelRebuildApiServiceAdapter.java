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
    private final TenantContext operatorContext;

    public DepartmentReadModelRebuildApiServiceAdapter(final DepartmentSyncService departmentSyncService,
                                                       final TenantContext operatorContext) {
        this.departmentSyncService = departmentSyncService;
        this.operatorContext = operatorContext;
    }

    @Override
    public int rebuildReadModels(final Long operatorId,
                                 final LocalDate dateFrom,
                                 final LocalDate dateTo) {
        return this.operatorContext.runAs(TenantId.of(operatorId), this.departmentSyncService::syncReadModels);
    }
}
