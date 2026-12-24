package com.warehouse.organisationstructure.tenant.application.port.primary.result;

import com.warehouse.organisationstructure.tenant.domain.vo.TenantSnapshot;
import com.warehouse.organisationstructure.tenantconfiguration.domain.vo.TenantConfiguration;

public record TenantView(TenantSnapshot tenant, TenantConfiguration configuration) {
}
