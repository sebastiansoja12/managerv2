package com.warehouse.platformadministration.application.port.primary;

import com.warehouse.commonassets.identificator.TenantId;
import com.warehouse.commonassets.identificator.UserId;
import com.warehouse.platformadministration.application.port.secondary.TenantServicePort;
import com.warehouse.platformadministration.application.port.secondary.TenantSessionServicePort;
import com.warehouse.platformadministration.domain.exception.TenantNotFoundException;
import com.warehouse.platformadministration.domain.vo.TenantAccess;
import com.warehouse.platformadministration.domain.vo.TenantScope;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class TenantAccessPortImplTest {

    private static final TenantId TENANT_ID = TenantId.of(20L);

    private final TenantServicePort tenantServicePort = mock(TenantServicePort.class);

    private final TenantSessionServicePort tenantSessionServicePort = mock(TenantSessionServicePort.class);

    private final TenantAccessPort port = new TenantAccessPortImpl(tenantServicePort, tenantSessionServicePort);

    @Test
    void shouldReturnActiveSessionsOfTenant() {
        when(tenantServicePort.findScope(TENANT_ID)).thenReturn(Optional.of(new TenantScope(TENANT_ID, new UserId(1L))));
        when(tenantSessionServicePort.countActiveSessions(TENANT_ID)).thenReturn(7L);

        assertThat(port.findAccess(TENANT_ID)).isEqualTo(new TenantAccess(TENANT_ID, 7L));
    }

    @Test
    void shouldRevokeSessionsOfExistingTenant() {
        when(tenantServicePort.findScope(TENANT_ID)).thenReturn(Optional.of(new TenantScope(TENANT_ID, new UserId(1L))));

        port.revokeSessions(TENANT_ID);

        verify(tenantSessionServicePort).revokeSessions(TENANT_ID);
    }

    @Test
    void shouldNotRevokeSessionsOfUnknownTenant() {
        when(tenantServicePort.findScope(TENANT_ID)).thenReturn(Optional.empty());

        assertThrows(TenantNotFoundException.class, () -> port.revokeSessions(TENANT_ID));

        verify(tenantSessionServicePort, never()).revokeSessions(any());
    }
}
