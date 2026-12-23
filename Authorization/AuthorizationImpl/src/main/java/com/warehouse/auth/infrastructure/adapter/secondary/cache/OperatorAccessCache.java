package com.warehouse.auth.infrastructure.adapter.secondary.cache;

import com.warehouse.commonassets.identificator.TenantId;

import java.time.Instant;
import java.util.Optional;

public interface OperatorAccessCache {

    Optional<CachedSessionRevocation> findSessionRevocation(final TenantId operatorId);

    void putSessionRevocation(final TenantId operatorId, final CachedSessionRevocation revocation);

    Optional<Boolean> findOperatorActive(final TenantId operatorId);

    void putOperatorActive(final TenantId operatorId, final boolean active);

    record CachedSessionRevocation(Instant revokedAt) {

        public static CachedSessionRevocation of(final Optional<Instant> revokedAt) {
            return new CachedSessionRevocation(revokedAt.orElse(null));
        }

        public Optional<Instant> asOptional() {
            return Optional.ofNullable(revokedAt);
        }
    }
}
