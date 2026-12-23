package com.warehouse.platformadministration.application.port.primary;

import com.warehouse.commonassets.identificator.TenantId;
import com.warehouse.commonassets.identificator.PlatformOwnerId;
import com.warehouse.commonassets.identificator.UserId;
import com.warehouse.platformadministration.application.port.primary.command.EraseTenantDataCommand;
import com.warehouse.platformadministration.application.port.secondary.TenantCourierServicePort;
import com.warehouse.platformadministration.application.port.secondary.TenantDataErasureRepository;
import com.warehouse.platformadministration.application.port.secondary.TenantDepartmentServicePort;
import com.warehouse.platformadministration.application.port.secondary.TenantDeviceServicePort;
import com.warehouse.platformadministration.application.port.secondary.TenantServicePort;
import com.warehouse.platformadministration.application.port.secondary.TenantSessionServicePort;
import com.warehouse.platformadministration.application.port.secondary.TenantShipmentSettingsServicePort;
import com.warehouse.platformadministration.application.port.secondary.TenantUserServicePort;
import com.warehouse.platformadministration.application.port.secondary.PlatformActorServicePort;
import com.warehouse.platformadministration.application.port.secondary.PlatformAuditRepository;
import com.warehouse.platformadministration.domain.exception.TenantDataErasureNotAllowedException;
import com.warehouse.platformadministration.domain.exception.PlatformActorRequiredException;
import com.warehouse.platformadministration.domain.model.TenantDataErasure;
import com.warehouse.platformadministration.domain.model.TenantDataExport;
import com.warehouse.platformadministration.domain.vo.TenantProfile;
import com.warehouse.platformadministration.domain.vo.TenantScope;
import com.warehouse.platformadministration.domain.vo.PlatformActor;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InOrder;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class TenantDataPortImplTest {

    private static final Instant NOW = Instant.parse("2026-10-17T10:00:00Z");

    private static final TenantId TENANT_ID = TenantId.of(20L);

    private static final TenantScope SCOPE = new TenantScope(TENANT_ID, new UserId(1L));

    private final TenantServicePort tenantServicePort = mock(TenantServicePort.class);

    private final TenantUserServicePort tenantUserServicePort = mock(TenantUserServicePort.class);

    private final TenantDepartmentServicePort tenantDepartmentServicePort = mock(TenantDepartmentServicePort.class);

    private final TenantCourierServicePort tenantCourierServicePort = mock(TenantCourierServicePort.class);

    private final TenantDeviceServicePort tenantDeviceServicePort = mock(TenantDeviceServicePort.class);

    private final TenantShipmentSettingsServicePort settingsServicePort = mock(TenantShipmentSettingsServicePort.class);

    private final TenantSessionServicePort tenantSessionServicePort = mock(TenantSessionServicePort.class);

    private final PlatformAuditRepository platformAuditRepository = mock(PlatformAuditRepository.class);

    private final TenantDataErasureRepository erasureRepository = mock(TenantDataErasureRepository.class);

    private final PlatformActorServicePort platformActorServicePort = mock(PlatformActorServicePort.class);

    private final TenantDataPort port = new TenantDataPortImpl(tenantServicePort, tenantUserServicePort,
            tenantDepartmentServicePort, tenantCourierServicePort, tenantDeviceServicePort, settingsServicePort,
            tenantSessionServicePort, platformAuditRepository, erasureRepository, platformActorServicePort,
            Clock.fixed(NOW, ZoneOffset.UTC));

    @BeforeEach
    void setUp() {
        when(tenantServicePort.findScope(TENANT_ID)).thenReturn(Optional.of(SCOPE));
        when(platformActorServicePort.currentActor()).thenReturn(Optional.of(
                new PlatformActor(new PlatformOwnerId(1L), "owner", false, null, null)));
        when(erasureRepository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));
    }

    @Test
    void shouldExportTenantDataWithEmptySettingsWhenMissing() {
        when(tenantServicePort.findProfile(TENANT_ID)).thenReturn(Optional.of(profile("ACTIVE")));
        when(settingsServicePort.find(SCOPE)).thenReturn(Optional.empty());
        when(tenantUserServicePort.findAll(SCOPE)).thenReturn(List.of());

        final TenantDataExport export = port.export(TENANT_ID);

        assertThat(export.exportedAt()).isEqualTo(NOW);
        assertThat(export.exportedBy()).isEqualTo("owner");
        assertThat(export.shipmentSettings().values()).isEmpty();
        verify(platformAuditRepository).findLatest(TENANT_ID, TenantDataPortImpl.AUDIT_EXPORT_LIMIT);
    }

    @Test
    void shouldRefuseErasureOfActiveTenant() {
        when(tenantServicePort.findProfile(TENANT_ID)).thenReturn(Optional.of(profile("ACTIVE")));

        final TenantDataErasureNotAllowedException exception = assertThrows(
                TenantDataErasureNotAllowedException.class,
                () -> port.erase(TENANT_ID, new EraseTenantDataCommand("Acme")));

        assertThat(exception.getReason()).isEqualTo(TenantDataErasure.TENANT_ACTIVE);
        verify(tenantUserServicePort, never()).anonymizeAll(any());
    }

    @Test
    void shouldRefuseErasureWithoutMatchingConfirmation() {
        when(tenantServicePort.findProfile(TENANT_ID)).thenReturn(Optional.of(profile("INACTIVE")));

        final TenantDataErasureNotAllowedException exception = assertThrows(
                TenantDataErasureNotAllowedException.class,
                () -> port.erase(TENANT_ID, new EraseTenantDataCommand("acme")));

        assertThat(exception.getReason()).isEqualTo(TenantDataErasure.CONFIRMATION_MISMATCH);
    }

    @Test
    void shouldRefuseErasureDuringImpersonation() {
        when(platformActorServicePort.currentActor()).thenReturn(Optional.of(
                new PlatformActor(new PlatformOwnerId(1L), "owner", true, new UserId(5L), TENANT_ID)));

        assertThrows(PlatformActorRequiredException.class,
                () -> port.erase(TENANT_ID, new EraseTenantDataCommand("Acme")));
    }

    @Test
    void shouldRevokeSessionsBeforeAnonymizingAndRecordErasure() {
        when(tenantServicePort.findProfile(TENANT_ID)).thenReturn(Optional.of(profile("INACTIVE")));
        when(tenantUserServicePort.anonymizeAll(SCOPE)).thenReturn(4);
        when(tenantCourierServicePort.anonymizeAll(SCOPE)).thenReturn(2);
        when(tenantDeviceServicePort.retireAll(SCOPE)).thenReturn(3);

        final TenantDataErasure erasure = port.erase(TENANT_ID, new EraseTenantDataCommand(" Acme "));

        final InOrder order = inOrder(tenantSessionServicePort, tenantUserServicePort, erasureRepository);
        order.verify(tenantSessionServicePort).revokeSessions(TENANT_ID);
        order.verify(tenantUserServicePort).anonymizeAll(SCOPE);
        order.verify(erasureRepository).save(any());
        assertThat(erasure).isEqualTo(new TenantDataErasure(null, TENANT_ID, "owner", NOW, 4, 2, 3));
    }

    private TenantProfile profile(final String status) {
        return new TenantProfile(TENANT_ID, "Acme", "1234567890", "office@acme.pl", "+48123", null, null, null,
                status, NOW);
    }
}
