package com.warehouse.platformadministration.application.port.primary;

import com.warehouse.commonassets.identificator.TenantId;
import com.warehouse.platformadministration.domain.model.TenantOnboarding;

public interface TenantOnboardingPort {

    TenantOnboarding find(final TenantId tenantId);
}
