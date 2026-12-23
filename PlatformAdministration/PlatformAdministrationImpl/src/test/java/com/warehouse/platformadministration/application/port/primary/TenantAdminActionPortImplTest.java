package com.warehouse.platformadministration.application.port.primary;

import com.warehouse.commonassets.identificator.TenantId;
import com.warehouse.platformadministration.application.port.secondary.DepartmentAssignmentRunServicePort;
import com.warehouse.platformadministration.application.port.secondary.TenantJobServicePort;
import com.warehouse.platformadministration.application.port.secondary.TenantServicePort;
import com.warehouse.platformadministration.application.service.TenantJobRegistry;
import com.warehouse.platformadministration.domain.enumeration.TenantJobType;
import com.warehouse.platformadministration.domain.exception.TenantNotFoundException;
import com.warehouse.platformadministration.domain.vo.TenantJobRun;
import com.warehouse.platformadministration.domain.vo.TenantProfile;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class TenantAdminActionPortImplTest {

    private static final TenantId TENANT_ID = TenantId.of(20L);

    private final TenantServicePort tenantServicePort = mock(TenantServicePort.class);

    private final TenantJobServicePort planningJob = mock(TenantJobServicePort.class);

    private final DepartmentAssignmentRunServicePort taskServicePort = mock(DepartmentAssignmentRunServicePort.class);

    private TenantAdminActionPortImpl tenantAdminActionPort;

    @BeforeEach
    void setUp() {
        when(planningJob.jobType()).thenReturn(TenantJobType.COURIER_ASSIGNMENT_ORCHESTRATION);
        tenantAdminActionPort = new TenantAdminActionPortImpl(tenantServicePort,
                new TenantJobRegistry(List.of(planningJob)), taskServicePort);
    }

    @Test
    void shouldListRegisteredJobs() {
        assertThat(tenantAdminActionPort.jobTypes()).containsExactly(TenantJobType.COURIER_ASSIGNMENT_ORCHESTRATION);
    }

    @Test
    void shouldRunSelectedJobForActiveTenant() {
        final TenantJobRun run = new TenantJobRun(TenantJobType.COURIER_ASSIGNMENT_ORCHESTRATION, false, 3, 2);
        when(tenantServicePort.findProfile(TENANT_ID)).thenReturn(Optional.of(profile("ACTIVE")));
        when(planningJob.run(TENANT_ID)).thenReturn(run);

        assertThat(tenantAdminActionPort.runJob(TENANT_ID, TenantJobType.COURIER_ASSIGNMENT_ORCHESTRATION))
                .isEqualTo(run);
    }

    @Test
    void shouldRejectJobThatIsNotRegistered() {
        when(tenantServicePort.findProfile(TENANT_ID)).thenReturn(Optional.of(profile("ACTIVE")));

        assertThatThrownBy(() -> tenantAdminActionPort.runJob(TENANT_ID,
                TenantJobType.DRIVER_LICENSE_VALIDATION)).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void shouldRejectJobForInactiveTenant() {
        when(tenantServicePort.findProfile(TENANT_ID)).thenReturn(Optional.of(profile("INACTIVE")));

        assertThatThrownBy(() -> tenantAdminActionPort.runJob(TENANT_ID,
                TenantJobType.COURIER_ASSIGNMENT_ORCHESTRATION)).isInstanceOf(IllegalStateException.class);
        verify(planningJob, never()).run(TENANT_ID);
    }

    @Test
    void shouldRejectJobForUnknownTenant() {
        when(tenantServicePort.findProfile(TENANT_ID)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> tenantAdminActionPort.runJob(TENANT_ID,
                TenantJobType.COURIER_ASSIGNMENT_ORCHESTRATION)).isInstanceOf(TenantNotFoundException.class);
    }

    @Test
    void shouldReadLatestCourierAssignmentRuns() {
        when(tenantServicePort.findProfile(TENANT_ID)).thenReturn(Optional.of(profile("INACTIVE")));
        when(taskServicePort.findLatest(TENANT_ID, TenantAdminActionPortImpl.COURIER_ASSIGNMENT_RUNS_LIMIT))
                .thenReturn(List.of());

        assertThat(tenantAdminActionPort.findCourierAssignmentRuns(TENANT_ID)).isEmpty();
    }

    private static TenantProfile profile(final String status) {
        return new TenantProfile(TENANT_ID, "Acme", "1234567890", "office@acme.pl", "+48123", null, null, null,
                status, Instant.parse("2026-11-01T10:00:00Z"));
    }
}
