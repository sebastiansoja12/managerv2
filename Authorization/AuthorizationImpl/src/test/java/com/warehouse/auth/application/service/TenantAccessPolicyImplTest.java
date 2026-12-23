package com.warehouse.auth.application.service;

import com.warehouse.auth.application.port.secondary.TenantSessionRepository;
import com.warehouse.auth.application.port.secondary.TenantStatusServicePort;
import com.warehouse.commonassets.identificator.TenantId;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

class TenantAccessPolicyImplTest {

    private static final TenantId TENANT_ID = TenantId.of(20L);

    private static final Instant REVOKED_AT = Instant.parse("2026-10-17T10:00:00.700Z");

    private final TenantStatusServicePort tenantStatusServicePort = mock(TenantStatusServicePort.class);

    private final TenantSessionRepository tenantSessionRepository = mock(TenantSessionRepository.class);

    private final TenantAccessPolicy policy = new TenantAccessPolicyImpl(tenantStatusServicePort,
            tenantSessionRepository);

    @Test
    void shouldAllowActiveTenantWithoutRevokedSessions() {
        when(tenantStatusServicePort.isActive(TENANT_ID)).thenReturn(true);
        when(tenantSessionRepository.findSessionsRevokedAt(TENANT_ID)).thenReturn(Optional.empty());

        assertThat(policy.allowsAccess(TENANT_ID, Instant.now(), false)).isTrue();
    }

    @Test
    void shouldRejectUserOfBlockedTenant() {
        when(tenantStatusServicePort.isActive(TENANT_ID)).thenReturn(false);

        assertThat(policy.allowsAccess(TENANT_ID, Instant.now(), false)).isFalse();
    }

    @Test
    void shouldAllowImpersonationOfBlockedTenant() {
        when(tenantStatusServicePort.isActive(TENANT_ID)).thenReturn(false);
        when(tenantSessionRepository.findSessionsRevokedAt(TENANT_ID)).thenReturn(Optional.empty());

        assertThat(policy.allowsAccess(TENANT_ID, Instant.now(), true)).isTrue();
    }

    @Test
    void shouldRejectTokenIssuedBeforeSessionsWereRevoked() {
        when(tenantStatusServicePort.isActive(TENANT_ID)).thenReturn(true);
        when(tenantSessionRepository.findSessionsRevokedAt(TENANT_ID)).thenReturn(Optional.of(REVOKED_AT));

        assertThat(policy.allowsAccess(TENANT_ID, Instant.parse("2026-10-17T09:59:59Z"), false)).isFalse();
    }

    @Test
    void shouldAllowTokenIssuedInSameSecondAfterRevocation() {
        when(tenantStatusServicePort.isActive(TENANT_ID)).thenReturn(true);
        when(tenantSessionRepository.findSessionsRevokedAt(TENANT_ID)).thenReturn(Optional.of(REVOKED_AT));

        assertThat(policy.allowsAccess(TENANT_ID, Instant.parse("2026-10-17T10:00:00Z"), false)).isTrue();
    }

    @Test
    void shouldRejectTokenWithoutIssueDateAfterRevocation() {
        when(tenantStatusServicePort.isActive(TENANT_ID)).thenReturn(true);
        when(tenantSessionRepository.findSessionsRevokedAt(TENANT_ID)).thenReturn(Optional.of(REVOKED_AT));

        assertThat(policy.allowsAccess(TENANT_ID, null, false)).isFalse();
    }

    @Test
    void shouldAllowAccountsWithoutTenant() {
        assertThat(policy.allowsAccess(null, Instant.now(), false)).isTrue();

        verifyNoInteractions(tenantStatusServicePort, tenantSessionRepository);
    }
}
