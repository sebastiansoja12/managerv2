package com.warehouse.auth.configuration;

import com.warehouse.auth.TenantSessionApiService;
import com.warehouse.auth.application.port.primary.TenantSessionPort;
import com.warehouse.auth.application.port.primary.TenantSessionPortImpl;
import com.warehouse.auth.application.port.secondary.TenantSessionRepository;
import com.warehouse.auth.application.port.secondary.TenantStatusServicePort;
import com.warehouse.auth.application.service.TenantAccessPolicy;
import com.warehouse.auth.application.service.TenantAccessPolicyImpl;
import com.warehouse.auth.infrastructure.adapter.primary.TenantSessionApiServiceAdapter;
import com.warehouse.auth.infrastructure.adapter.secondary.TenantSessionRepositoryImpl;
import com.warehouse.auth.infrastructure.adapter.secondary.TenantSessionRevocationReadRepository;
import com.warehouse.auth.infrastructure.adapter.secondary.TenantStatusServiceAdapter;
import com.warehouse.auth.infrastructure.adapter.secondary.RefreshTokenReadRepository;
import com.warehouse.auth.infrastructure.adapter.secondary.cache.InMemoryTenantAccessCache;
import com.warehouse.auth.infrastructure.adapter.secondary.cache.TenantAccessCache;
import com.warehouse.auth.infrastructure.adapter.secondary.cache.RedisTenantAccessCache;
import com.warehouse.organisationstructure.api.TenantApiService;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.core.StringRedisTemplate;

import java.time.Clock;

@Configuration
public class TenantAccessConfiguration {

    @Bean("auth.inMemoryTenantAccessCache")
    @ConditionalOnProperty(name = "manager.redis.enabled", havingValue = "false", matchIfMissing = true)
    public TenantAccessCache inMemoryTenantAccessCache() {
        return new InMemoryTenantAccessCache(Clock.systemUTC());
    }

    @Bean("auth.redisTenantAccessCache")
    @ConditionalOnProperty(name = "manager.redis.enabled", havingValue = "true")
    public TenantAccessCache redisTenantAccessCache(final StringRedisTemplate stringRedisTemplate) {
        return new RedisTenantAccessCache(stringRedisTemplate);
    }

    @Bean("auth.tenantSessionRepository")
    public TenantSessionRepository tenantSessionRepository(
            final RefreshTokenReadRepository refreshTokenReadRepository,
            final TenantSessionRevocationReadRepository tenantSessionRevocationReadRepository,
            final TenantAccessCache tenantAccessCache) {
        return new TenantSessionRepositoryImpl(refreshTokenReadRepository, tenantSessionRevocationReadRepository,
                tenantAccessCache);
    }

    @Bean("auth.tenantStatusServicePort")
    public TenantStatusServicePort tenantStatusServicePort(
            final ObjectProvider<TenantApiService> tenantApiService,
            final TenantAccessCache tenantAccessCache) {
        return new TenantStatusServiceAdapter(tenantApiService, tenantAccessCache);
    }

    @Bean
    public TenantAccessPolicy tenantAccessPolicy(final TenantStatusServicePort tenantStatusServicePort,
                                                     final TenantSessionRepository tenantSessionRepository) {
        return new TenantAccessPolicyImpl(tenantStatusServicePort, tenantSessionRepository);
    }

    @Bean
    public TenantSessionPort tenantSessionPort(final TenantSessionRepository tenantSessionRepository) {
        return new TenantSessionPortImpl(tenantSessionRepository, Clock.systemUTC());
    }

    @Bean
    public TenantSessionApiService tenantSessionApiService(final TenantSessionPort tenantSessionPort) {
        return new TenantSessionApiServiceAdapter(tenantSessionPort);
    }
}
