package com.warehouse.auth.infrastructure.adapter.secondary;

import com.warehouse.auth.application.port.secondary.TenantSessionRepository;
import com.warehouse.auth.infrastructure.adapter.secondary.cache.TenantAccessCache;
import com.warehouse.auth.infrastructure.adapter.secondary.cache.TenantAccessCache.CachedSessionRevocation;
import com.warehouse.auth.infrastructure.adapter.secondary.entity.TenantSessionRevocationEntity;
import com.warehouse.commonassets.identificator.TenantId;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Optional;

public class TenantSessionRepositoryImpl implements TenantSessionRepository {

    private final RefreshTokenReadRepository refreshTokenReadRepository;

    private final TenantSessionRevocationReadRepository revocationReadRepository;

    private final TenantAccessCache tenantAccessCache;

    public TenantSessionRepositoryImpl(final RefreshTokenReadRepository refreshTokenReadRepository,
                                         final TenantSessionRevocationReadRepository revocationReadRepository,
                                         final TenantAccessCache tenantAccessCache) {
        this.refreshTokenReadRepository = refreshTokenReadRepository;
        this.revocationReadRepository = revocationReadRepository;
        this.tenantAccessCache = tenantAccessCache;
    }

    @Override
    public long countActiveRefreshTokens(final TenantId tenantId, final Instant now) {
        return refreshTokenReadRepository.countActiveForTenant(tenantId.value(),
                LocalDateTime.ofInstant(now, ZoneId.systemDefault()));
    }

    @Override
    public int deleteRefreshTokens(final TenantId tenantId) {
        return refreshTokenReadRepository.deleteAllForTenant(tenantId.value());
    }

    @Override
    public Optional<Instant> findSessionsRevokedAt(final TenantId tenantId) {
        return tenantAccessCache.findSessionRevocation(tenantId)
                .map(CachedSessionRevocation::asOptional)
                .orElseGet(() -> {
                    final Optional<Instant> revokedAt = revocationReadRepository.findById(tenantId.value())
                            .map(TenantSessionRevocationEntity::getRevokedAt);
                    tenantAccessCache.putSessionRevocation(tenantId, CachedSessionRevocation.of(revokedAt));
                    return revokedAt;
                });
    }

    @Override
    public void markSessionsRevoked(final TenantId tenantId, final Instant revokedAt) {
        revocationReadRepository.save(new TenantSessionRevocationEntity(tenantId.value(), revokedAt));
        tenantAccessCache.putSessionRevocation(tenantId, new CachedSessionRevocation(revokedAt));
    }
}
