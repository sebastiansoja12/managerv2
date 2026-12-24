package com.warehouse.platformadministration.domain.model;

import com.warehouse.commonassets.identificator.TenantId;
import com.warehouse.platformadministration.domain.vo.OnboardingStep;

import java.util.List;

public record TenantOnboarding(TenantId tenantId, List<OnboardingStep> steps) {

    public TenantOnboarding {
        steps = List.copyOf(steps);
    }

    public long completedSteps() {
        return steps.stream().filter(OnboardingStep::completed).count();
    }

    public boolean complete() {
        return completedSteps() == steps.size();
    }
}
