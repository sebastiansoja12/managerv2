package com.warehouse.auth.application.port.secondary;

import com.warehouse.commonassets.identificator.TenantId;

import java.time.Instant;
import java.util.Optional;

public interface OperatorSessionRepository {

    long countActiveRefreshTokens(final TenantId operatorId, final Instant now);

    int deleteRefreshTokens(final TenantId operatorId);

    Optional<Instant> findSessionsRevokedAt(final TenantId operatorId);

    void markSessionsRevoked(final TenantId operatorId, final Instant revokedAt);
}
