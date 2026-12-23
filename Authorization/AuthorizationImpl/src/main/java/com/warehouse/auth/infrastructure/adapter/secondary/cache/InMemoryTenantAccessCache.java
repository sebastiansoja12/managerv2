package com.warehouse.auth.infrastructure.adapter.secondary.cache;

import com.warehouse.commonassets.identificator.TenantId;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

public class InMemoryTenantAccessCache implements TenantAccessCache {

    private static final Duration CACHE_TTL = Duration.ofSeconds(15);

    private final Clock clock;

    private final Map<Long, Expiring<CachedSessionRevocation>> revocations = new ConcurrentHashMap<>();

    private final Map<Long, Expiring<Boolean>> statuses = new ConcurrentHashMap<>();

    public InMemoryTenantAccessCache(final Clock clock) {
        this.clock = clock;
    }

    @Override
    public Optional<CachedSessionRevocation> findSessionRevocation(final TenantId tenantId) {
        return find(revocations, tenantId);
    }

    @Override
    public void putSessionRevocation(final TenantId tenantId, final CachedSessionRevocation revocation) {
        revocations.put(tenantId.value(), new Expiring<>(revocation, Instant.now(clock).plus(CACHE_TTL)));
    }

    @Override
    public Optional<Boolean> findTenantActive(final TenantId tenantId) {
        return find(statuses, tenantId);
    }

    @Override
    public void putTenantActive(final TenantId tenantId, final boolean active) {
        statuses.put(tenantId.value(), new Expiring<>(active, Instant.now(clock).plus(CACHE_TTL)));
    }

    private <T> Optional<T> find(final Map<Long, Expiring<T>> entries, final TenantId tenantId) {
        final Expiring<T> entry = entries.get(tenantId.value());
        if (entry == null || !entry.expiresAt().isAfter(Instant.now(clock))) {
            return Optional.empty();
        }
        return Optional.of(entry.value());
    }

    private record Expiring<T>(T value, Instant expiresAt) {
    }
}
