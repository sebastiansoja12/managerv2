package com.warehouse.platformadministration.application.port.primary;

import com.warehouse.commonassets.identificator.TenantId;
import com.warehouse.platformadministration.application.port.secondary.TenantCourierServicePort;
import com.warehouse.platformadministration.application.port.secondary.TenantDepartmentServicePort;
import com.warehouse.platformadministration.application.port.secondary.TenantGeocodingServicePort;
import com.warehouse.platformadministration.application.port.secondary.TenantServicePort;
import com.warehouse.platformadministration.application.port.secondary.TenantShipmentServicePort;
import com.warehouse.platformadministration.application.port.secondary.TenantUserServicePort;
import com.warehouse.platformadministration.domain.exception.TenantNotFoundException;
import com.warehouse.platformadministration.domain.model.TenantOnboarding;
import com.warehouse.platformadministration.domain.vo.OnboardingStep;
import com.warehouse.platformadministration.domain.vo.OnboardingStepType;
import com.warehouse.platformadministration.domain.vo.TenantScope;

import java.util.List;

public class TenantOnboardingPortImpl implements TenantOnboardingPort {

    private static final String SUPERADMIN_ROLE = "SUPERADMIN";

    private final TenantServicePort tenantServicePort;

    private final TenantUserServicePort tenantUserServicePort;

    private final TenantDepartmentServicePort tenantDepartmentServicePort;

    private final TenantCourierServicePort tenantCourierServicePort;

    private final TenantGeocodingServicePort tenantGeocodingServicePort;

    private final TenantShipmentServicePort tenantShipmentServicePort;

    public TenantOnboardingPortImpl(final TenantServicePort tenantServicePort,
                                      final TenantUserServicePort tenantUserServicePort,
                                      final TenantDepartmentServicePort tenantDepartmentServicePort,
                                      final TenantCourierServicePort tenantCourierServicePort,
                                      final TenantGeocodingServicePort tenantGeocodingServicePort,
                                      final TenantShipmentServicePort tenantShipmentServicePort) {
        this.tenantServicePort = tenantServicePort;
        this.tenantUserServicePort = tenantUserServicePort;
        this.tenantDepartmentServicePort = tenantDepartmentServicePort;
        this.tenantCourierServicePort = tenantCourierServicePort;
        this.tenantGeocodingServicePort = tenantGeocodingServicePort;
        this.tenantShipmentServicePort = tenantShipmentServicePort;
    }

    @Override
    public TenantOnboarding find(final TenantId tenantId) {
        final TenantScope scope = tenantServicePort.findScope(tenantId)
                .orElseThrow(() -> new TenantNotFoundException(tenantId));
        final long superadmins = tenantUserServicePort.findAll(scope)
                .stream()
                .filter(user -> SUPERADMIN_ROLE.equals(user.role()) && !user.deleted())
                .count();
        return new TenantOnboarding(tenantId, List.of(
                OnboardingStep.counted(OnboardingStepType.DEPARTMENT, tenantDepartmentServicePort.findAll(scope).size()),
                OnboardingStep.counted(OnboardingStepType.SUPERADMIN, superadmins),
                OnboardingStep.flag(OnboardingStepType.GEOCODING, tenantGeocodingServicePort.hasEnabledConfiguration(scope)),
                OnboardingStep.counted(OnboardingStepType.COURIER, tenantCourierServicePort.findAll(scope).size()),
                OnboardingStep.flag(OnboardingStepType.TEST_SHIPMENT, tenantShipmentServicePort.hasAnyShipment(scope))));
    }
}
