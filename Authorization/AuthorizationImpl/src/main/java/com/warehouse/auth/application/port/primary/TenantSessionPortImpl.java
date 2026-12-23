package com.warehouse.auth.application.port.primary;

import com.warehouse.auth.application.port.secondary.TenantSessionRepository;
import com.warehouse.commonassets.identificator.TenantId;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.Clock;
import java.time.Instant;

public class TenantSessionPortImpl implements TenantSessionPort {

    private static final Logger log = LoggerFactory.getLogger(TenantSessionPortImpl.class);

    private final TenantSessionRepository tenantSessionRepository;

    private final Clock clock;

    public TenantSessionPortImpl(final TenantSessionRepository tenantSessionRepository, final Clock clock) {
        this.tenantSessionRepository = tenantSessionRepository;
        this.clock = clock;
    }

    @Override
    public long countActiveSessions(final TenantId tenantId) {
        return tenantSessionRepository.countActiveRefreshTokens(tenantId, Instant.now(clock));
    }

    @Override
    public void revokeSessions(final TenantId tenantId) {
        final Instant revokedAt = Instant.now(clock);
        tenantSessionRepository.markSessionsRevoked(tenantId, revokedAt);
        final int deletedTokens = tenantSessionRepository.deleteRefreshTokens(tenantId);
        log.info("Revoked sessions of tenant {}: {} refresh tokens removed", tenantId.value(), deletedTokens);
    }
}
