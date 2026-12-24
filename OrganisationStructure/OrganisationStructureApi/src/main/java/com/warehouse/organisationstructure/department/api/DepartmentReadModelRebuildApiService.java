package com.warehouse.organisationstructure.department.api;

import java.time.LocalDate;

public interface DepartmentReadModelRebuildApiService {

    int rebuildReadModels(Long tenantId, LocalDate dateFrom, LocalDate dateTo);
}
