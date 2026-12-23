package com.warehouse.organisationstructure.department.infrastructure.adapter.secondary;

import com.warehouse.commonassets.identificator.DepartmentId;
import com.warehouse.organisationstructure.department.application.port.secondary.DepartmentStatusPolicyServicePort;
import com.warehouse.organisationstructure.department.domain.vo.DepartmentStatusPolicy;
import com.warehouse.organisationstructure.tenantconfiguration.domain.vo.DepartmentConfiguration;
import com.warehouse.organisationstructure.tenantconfiguration.domain.vo.DepartmentLifecyclePolicy;
import com.warehouse.organisationstructure.tenantconfiguration.domain.enumeration.DepartmentWorkTransferMode;
import com.warehouse.organisationstructure.tenantconfiguration.application.port.primary.TenantConfigurationPort;

public class DepartmentStatusPolicyServiceAdapter implements DepartmentStatusPolicyServicePort {

    private final TenantConfigurationPort tenantConfigurationPort;

    public DepartmentStatusPolicyServiceAdapter(final TenantConfigurationPort tenantConfigurationPort) {
        this.tenantConfigurationPort = tenantConfigurationPort;
    }

    @Override
    public DepartmentStatusPolicy policyFor(final DepartmentId departmentId) {
        final DepartmentConfiguration configuration = tenantConfigurationPort.getDepartmentConfiguration(departmentId);
        final DepartmentLifecyclePolicy lifecyclePolicy = configuration.getLifecyclePolicy();
        return new DepartmentStatusPolicy(configuration.isPreventDepartmentDeletion(),
                configuration.isPreventDepartmentArchiving(),
                lifecyclePolicy.isRequireStatusChangeReason(),
                lifecyclePolicy.isBlockDeactivationWithActiveWork(),
                lifecyclePolicy.getWorkTransferOnDeactivation() == DepartmentWorkTransferMode.AUTOMATIC,
                lifecyclePolicy.getAutoArchiveInactiveAfterDays());
    }
}
