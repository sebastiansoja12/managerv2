package com.warehouse.organisationstructure.tenant.application.port.secondary;

import java.time.Instant;

import com.warehouse.organisationstructure.tenant.domain.vo.TenantSnapshot;
import com.warehouse.organisationstructure.tenantconfiguration.domain.vo.TenantConfiguration;

public interface TenantConfigurationEventServicePort {

    void publishTenantCreated(final TenantSnapshot snapshot, final TenantConfiguration configuration,
                                final Instant timestamp);
}
