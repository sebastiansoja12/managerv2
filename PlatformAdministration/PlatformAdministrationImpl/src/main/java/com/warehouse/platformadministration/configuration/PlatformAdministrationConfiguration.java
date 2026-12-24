package com.warehouse.platformadministration.configuration;

import com.warehouse.auth.UserApiService;
import com.warehouse.commonassets.context.TenantContext;
import com.warehouse.organisationstructure.api.TenantApiService;
import com.warehouse.organisationstructure.department.api.DepartmentApiService;
import com.warehouse.supplier.api.SupplierApiService;
import com.warehouse.platformadministration.application.port.primary.TenantDirectoryPort;
import com.warehouse.platformadministration.application.port.primary.TenantDirectoryPortImpl;
import com.warehouse.platformadministration.application.port.secondary.TenantCourierServicePort;
import com.warehouse.platformadministration.application.port.secondary.TenantDepartmentServicePort;
import com.warehouse.platformadministration.application.port.secondary.TenantServicePort;
import com.warehouse.platformadministration.application.port.secondary.TenantUserServicePort;
import com.warehouse.platformadministration.infrastructure.adapter.secondary.TenantCourierServiceAdapter;
import com.warehouse.platformadministration.infrastructure.adapter.secondary.TenantDepartmentServiceAdapter;
import com.warehouse.platformadministration.infrastructure.adapter.secondary.TenantScopeExecutor;
import com.warehouse.platformadministration.infrastructure.adapter.secondary.TenantServiceAdapter;
import com.warehouse.platformadministration.infrastructure.adapter.secondary.TenantUserServiceAdapter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class PlatformAdministrationConfiguration {

    @Bean
    public TenantDirectoryPort tenantDirectoryPort(final TenantServicePort tenantServicePort,
                                                       final TenantUserServicePort tenantUserServicePort,
                                                       final TenantDepartmentServicePort tenantDepartmentServicePort,
                                                       final TenantCourierServicePort tenantCourierServicePort) {
        return new TenantDirectoryPortImpl(tenantServicePort, tenantUserServicePort,
                tenantDepartmentServicePort, tenantCourierServicePort);
    }

    @Bean
    public TenantScopeExecutor tenantScopeExecutor(final TenantContext tenantContext) {
        return new TenantScopeExecutor(tenantContext);
    }

    @Bean("platformAdministration.tenantServicePort")
    public TenantServicePort tenantServicePort(final TenantApiService tenantApiService) {
        return new TenantServiceAdapter(tenantApiService);
    }

    @Bean("platformAdministration.tenantUserServicePort")
    public TenantUserServicePort tenantUserServicePort(final UserApiService userApiService,
                                                           final TenantScopeExecutor tenantScopeExecutor) {
        return new TenantUserServiceAdapter(userApiService, tenantScopeExecutor);
    }

    @Bean("platformAdministration.tenantDepartmentServicePort")
    public TenantDepartmentServicePort tenantDepartmentServicePort(final DepartmentApiService departmentApiService,
                                                                       final TenantScopeExecutor tenantScopeExecutor) {
        return new TenantDepartmentServiceAdapter(departmentApiService, tenantScopeExecutor);
    }

    @Bean("platformAdministration.tenantCourierServicePort")
    public TenantCourierServicePort tenantCourierServicePort(final SupplierApiService supplierApiService,
                                                                 final TenantScopeExecutor tenantScopeExecutor) {
        return new TenantCourierServiceAdapter(supplierApiService, tenantScopeExecutor);
    }
}
