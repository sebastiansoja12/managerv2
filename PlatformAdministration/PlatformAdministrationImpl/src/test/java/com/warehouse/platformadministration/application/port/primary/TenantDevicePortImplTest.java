package com.warehouse.platformadministration.application.port.primary;

import com.warehouse.commonassets.identificator.TenantId;
import com.warehouse.commonassets.identificator.UserId;
import com.warehouse.platformadministration.application.port.secondary.TenantDeviceServicePort;
import com.warehouse.platformadministration.application.port.secondary.TenantServicePort;
import com.warehouse.platformadministration.application.port.secondary.TenantUserServicePort;
import com.warehouse.platformadministration.domain.vo.TenantScope;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class TenantDevicePortImplTest {

    private static final TenantId TENANT_ID = TenantId.of(20L);

    private static final TenantScope SCOPE = new TenantScope(TENANT_ID, new UserId(1L));

    private final TenantServicePort tenantServicePort = mock(TenantServicePort.class);

    private final TenantDeviceServicePort tenantDeviceServicePort = mock(TenantDeviceServicePort.class);

    private final TenantUserServicePort tenantUserServicePort = mock(TenantUserServicePort.class);

    private final TenantDevicePort port = new TenantDevicePortImpl(tenantServicePort, tenantDeviceServicePort,
            tenantUserServicePort);

    @BeforeEach
    void setUp() {
        when(tenantServicePort.findScope(TENANT_ID)).thenReturn(Optional.of(SCOPE));
    }

    @Test
    void shouldRevokePairedDevice() {
        when(tenantDeviceServicePort.revoke(SCOPE, "T-1")).thenReturn(true);

        port.revokeDevice(TENANT_ID, "T-1");

        verify(tenantDeviceServicePort).revoke(SCOPE, "T-1");
    }

    @Test
    void shouldReportDeviceWithoutPairing() {
        when(tenantDeviceServicePort.revoke(SCOPE, "T-1")).thenReturn(false);

        assertThrows(IllegalStateException.class, () -> port.revokeDevice(TENANT_ID, "T-1"));
    }

    @Test
    void shouldAllowOnlyActiveOrBlockedStatus() {
        assertThrows(IllegalArgumentException.class, () -> port.changeDeviceStatus(TENANT_ID, "T-1", "LOST"));

        verify(tenantDeviceServicePort, never()).changeStatus(any(), anyString(), anyString());
    }

    @Test
    void shouldBlockDevice() {
        port.changeDeviceStatus(TENANT_ID, "T-1", "BLOCKED");

        verify(tenantDeviceServicePort).changeStatus(SCOPE, "T-1", "BLOCKED");
    }

    @Test
    void shouldRevokeUserApiKey() {
        port.revokeApiKey(TENANT_ID, new UserId(5L));

        verify(tenantUserServicePort).revokeApiKey(SCOPE, new UserId(5L));
    }
}
