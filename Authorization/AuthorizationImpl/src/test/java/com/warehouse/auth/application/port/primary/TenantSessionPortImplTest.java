package com.warehouse.auth.application.port.primary;

import com.warehouse.auth.application.port.secondary.TenantSessionRepository;
import com.warehouse.commonassets.identificator.TenantId;
import org.junit.jupiter.api.Test;
import org.mockito.InOrder;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class TenantSessionPortImplTest {

    private static final Instant NOW = Instant.parse("2026-10-17T10:00:00Z");

    private static final TenantId TENANT_ID = TenantId.of(20L);

    private final TenantSessionRepository tenantSessionRepository = mock(TenantSessionRepository.class);

    private final TenantSessionPort port = new TenantSessionPortImpl(tenantSessionRepository,
            Clock.fixed(NOW, ZoneOffset.UTC));

    @Test
    void shouldCountActiveSessionsAtCurrentTime() {
        when(tenantSessionRepository.countActiveRefreshTokens(TENANT_ID, NOW)).thenReturn(4L);

        assertThat(port.countActiveSessions(TENANT_ID)).isEqualTo(4L);
    }

    @Test
    void shouldMarkRevocationBeforeRemovingRefreshTokens() {
        port.revokeSessions(TENANT_ID);

        final InOrder order = inOrder(tenantSessionRepository);
        order.verify(tenantSessionRepository).markSessionsRevoked(TENANT_ID, NOW);
        order.verify(tenantSessionRepository).deleteRefreshTokens(TENANT_ID);
    }
}
