package com.warehouse.auth.infrastructure.adapter.secondary.cache;

import com.warehouse.commonassets.identificator.TenantId;

import java.time.Instant;
import java.util.Optional;

public interface TenantAccessCache {

    Optional<CachedSessionRevocation> findSessionRevocation(final TenantId tenantId);

    void putSessionRevocation(final TenantId tenantId, final CachedSessionRevocation revocation);

    Optional<Boolean> findTenantActive(final TenantId tenantId);

    void putTenantActive(final TenantId tenantId, final boolean active);

    record CachedSessionRevocation(Instant revokedAt) {

        public static CachedSessionRevocation of(final Optional<Instant> revokedAt) {
            return new CachedSessionRevocation(revokedAt.orElse(null));
        }

        public Optional<Instant> asOptional() {
            return Optional.ofNullable(revokedAt);
        }
    }
}
