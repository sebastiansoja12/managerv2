package com.warehouse.organisationstructure.subscription.infrastructure.adapter.secondary;

import com.warehouse.commonassets.identificator.TenantId;
import com.warehouse.organisationstructure.subscription.application.port.secondary.TenantSubscriptionRepository;
import com.warehouse.organisationstructure.subscription.domain.model.TenantSubscription;
import com.warehouse.organisationstructure.subscription.infrastructure.adapter.secondary.entity.TenantSubscriptionEntity;
import com.warehouse.organisationstructure.subscription.infrastructure.adapter.secondary.mapper.TenantSubscriptionEntityMapper;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

public class TenantSubscriptionRepositoryImpl implements TenantSubscriptionRepository {

    private static final Duration CACHE_TTL = Duration.ofSeconds(5);

    private static final int MAX_CACHE_SIZE = 10_000;

    private final TenantSubscriptionReadRepository repository;

    private final Clock clock;

    private final Map<TenantId, CachedTenantSubscription> cache = new ConcurrentHashMap<>();

    public TenantSubscriptionRepositoryImpl(final TenantSubscriptionReadRepository repository, final Clock clock) {
        this.repository = repository;
        this.clock = clock;
    }

    @Override
    public Optional<TenantSubscription> find(final TenantId tenantId) {
        final Instant now = Instant.now(clock);
        final CachedTenantSubscription cached = cache.get(tenantId);
        if (cached != null && cached.expiresAt().isAfter(now)) {
            return cached.entity().map(TenantSubscriptionEntityMapper::toModel);
        }
        final Optional<TenantSubscriptionEntity> entity = repository.findByTenantId(tenantId);
        cache(tenantId, entity, now);
        return entity.map(TenantSubscriptionEntityMapper::toModel);
    }

    @Override
    public TenantSubscription save(final TenantSubscription tenantSubscription) {
        final TenantSubscriptionEntity saved = repository.save(
                TenantSubscriptionEntityMapper.toEntity(tenantSubscription));
        cache(saved.tenantId(), Optional.of(saved), Instant.now(clock));
        return TenantSubscriptionEntityMapper.toModel(saved);
    }

    private void cache(final TenantId tenantId,
                       final Optional<TenantSubscriptionEntity> entity,
                       final Instant now) {
        if (cache.size() >= MAX_CACHE_SIZE) {
            cache.values().removeIf(cached -> !cached.expiresAt().isAfter(now));
        }
        if (cache.size() >= MAX_CACHE_SIZE) {
            cache.clear();
        }
        cache.put(tenantId, new CachedTenantSubscription(entity, now.plus(CACHE_TTL)));
    }

    private record CachedTenantSubscription(Optional<TenantSubscriptionEntity> entity, Instant expiresAt) {
    }
}
