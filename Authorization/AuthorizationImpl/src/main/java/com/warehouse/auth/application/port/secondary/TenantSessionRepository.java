package com.warehouse.auth.application.port.secondary;

import com.warehouse.commonassets.identificator.TenantId;

import java.time.Instant;
import java.util.Optional;

public interface TenantSessionRepository {

    long countActiveRefreshTokens(final TenantId tenantId, final Instant now);

    int deleteRefreshTokens(final TenantId tenantId);

    Optional<Instant> findSessionsRevokedAt(final TenantId tenantId);

    void markSessionsRevoked(final TenantId tenantId, final Instant revokedAt);
}
