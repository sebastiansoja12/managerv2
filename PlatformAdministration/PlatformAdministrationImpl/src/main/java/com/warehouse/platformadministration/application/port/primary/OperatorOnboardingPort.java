package com.warehouse.platformadministration.application.port.primary;

import com.warehouse.commonassets.identificator.TenantId;
import com.warehouse.platformadministration.domain.model.OperatorOnboarding;

public interface OperatorOnboardingPort {

    OperatorOnboarding find(final TenantId operatorId);
}
