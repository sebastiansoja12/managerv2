package com.warehouse.platformadministration.application.port.primary;

import com.warehouse.commonassets.identificator.DepartmentCode;
import com.warehouse.commonassets.identificator.TenantId;
import com.warehouse.commonassets.identificator.UserId;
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
import com.warehouse.platformadministration.domain.vo.TenantUser;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class TenantOnboardingPortImplTest {

    private static final TenantId TENANT_ID = TenantId.of(20L);

    private static final TenantScope SCOPE = new TenantScope(TENANT_ID, new UserId(1L));

    private final TenantServicePort tenantServicePort = mock(TenantServicePort.class);

    private final TenantUserServicePort tenantUserServicePort = mock(TenantUserServicePort.class);

    private final TenantDepartmentServicePort tenantDepartmentServicePort = mock(TenantDepartmentServicePort.class);

    private final TenantCourierServicePort tenantCourierServicePort = mock(TenantCourierServicePort.class);

    private final TenantGeocodingServicePort tenantGeocodingServicePort = mock(TenantGeocodingServicePort.class);

    private final TenantShipmentServicePort tenantShipmentServicePort = mock(TenantShipmentServicePort.class);

    private final TenantOnboardingPort port = new TenantOnboardingPortImpl(tenantServicePort,
            tenantUserServicePort, tenantDepartmentServicePort, tenantCourierServicePort,
            tenantGeocodingServicePort, tenantShipmentServicePort);

    @Test
    void shouldReportMissingOnboardingSteps() {
        when(tenantServicePort.findScope(TENANT_ID)).thenReturn(Optional.of(SCOPE));
        when(tenantUserServicePort.findAll(SCOPE)).thenReturn(List.of(
                user(1L, "SUPERADMIN", true), user(2L, "ADMIN", false)));
        when(tenantDepartmentServicePort.findAll(SCOPE)).thenReturn(List.of());
        when(tenantCourierServicePort.findAll(SCOPE)).thenReturn(List.of());
        when(tenantGeocodingServicePort.hasEnabledConfiguration(SCOPE)).thenReturn(true);
        when(tenantShipmentServicePort.hasAnyShipment(SCOPE)).thenReturn(false);

        final TenantOnboarding onboarding = port.find(TENANT_ID);

        assertThat(onboarding.steps()).containsExactly(
                new OnboardingStep(OnboardingStepType.DEPARTMENT, false, 0),
                new OnboardingStep(OnboardingStepType.SUPERADMIN, false, 0),
                new OnboardingStep(OnboardingStepType.GEOCODING, true, 1),
                new OnboardingStep(OnboardingStepType.COURIER, false, 0),
                new OnboardingStep(OnboardingStepType.TEST_SHIPMENT, false, 0));
        assertThat(onboarding.completedSteps()).isEqualTo(1);
        assertThat(onboarding.complete()).isFalse();
    }

    @Test
    void shouldRejectUnknownTenant() {
        when(tenantServicePort.findScope(TENANT_ID)).thenReturn(Optional.empty());

        assertThrows(TenantNotFoundException.class, () -> port.find(TENANT_ID));
    }

    private TenantUser user(final Long id, final String role, final boolean deleted) {
        return new TenantUser(new UserId(id), "user" + id, "First", "Last", "user@test.pl", role,
                new DepartmentCode("KT1"), deleted);
    }
}
