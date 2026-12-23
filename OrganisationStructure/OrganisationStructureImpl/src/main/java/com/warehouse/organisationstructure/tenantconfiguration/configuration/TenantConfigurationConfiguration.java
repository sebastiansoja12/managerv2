package com.warehouse.organisationstructure.tenantconfiguration.configuration;

import com.warehouse.auth.CurrentTenantService;
import com.warehouse.organisationstructure.tenantconfiguration.application.service.CurrentShipmentConfigurationUpdater;
import com.warehouse.auth.CurrentUserApiService;
import com.warehouse.organisationstructure.tenantconfiguration.application.port.primary.TenantConfigurationPort;
import com.warehouse.organisationstructure.tenantconfiguration.application.port.primary.TenantConfigurationPortImpl;
import com.warehouse.organisationstructure.tenantconfiguration.application.port.secondary.TenantConfigurationRepository;
import com.warehouse.organisationstructure.tenantconfiguration.application.service.TenantConfigurationService;
import com.warehouse.organisationstructure.tenantconfiguration.application.service.TenantConfigurationServiceImpl;
import com.warehouse.organisationstructure.tenantconfiguration.infrastructure.adapter.primary.TenantConfigurationServiceAdapter;
import com.warehouse.organisationstructure.tenantconfiguration.infrastructure.adapter.secondary.TenantConfigurationReadRepository;
import com.warehouse.organisationstructure.tenantconfiguration.infrastructure.adapter.secondary.TenantConfigurationRepositoryImpl;
import com.warehouse.organisationstructure.tenantconfiguration.infrastructure.adapter.secondary.cache.NoOpTenantConfigurationCache;
import com.warehouse.organisationstructure.tenantconfiguration.infrastructure.adapter.secondary.cache.TenantConfigurationCache;
import com.warehouse.organisationstructure.tenantconfiguration.infrastructure.adapter.secondary.cache.RedisTenantConfigurationCache;
import com.warehouse.commonassets.repository.BaseRepository;
import com.warehouse.commonassets.repository.TenantContextProvider;
import com.warehouse.organisationstructure.tenantconfiguration.application.port.secondary.DepartmentConfigurationOverrideRepository;
import com.warehouse.organisationstructure.tenantconfiguration.infrastructure.adapter.secondary.DepartmentConfigurationOverrideRepositoryImpl;
import com.warehouse.organisationstructure.tenantconfiguration.infrastructure.adapter.secondary.entity.DepartmentConfigurationOverrideEntity;
import com.warehouse.organisationstructure.tenantconfiguration.infrastructure.adapter.secondary.mapper.DepartmentConfigurationOverrideMapper;
import jakarta.persistence.EntityManager;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Lazy;
import org.springframework.data.redis.core.StringRedisTemplate;

@Configuration
public class TenantConfigurationConfiguration {

    @Bean("organisationstructure.noOpTenantConfigurationCache")
    @ConditionalOnProperty(name = "manager.redis.enabled", havingValue = "false", matchIfMissing = true)
    public TenantConfigurationCache noOpTenantConfigurationCache() {
        return new NoOpTenantConfigurationCache();
    }

    @Bean("organisationstructure.redisTenantConfigurationCache")
    @ConditionalOnProperty(name = "manager.redis.enabled", havingValue = "true")
    public TenantConfigurationCache redisTenantConfigurationCache(final StringRedisTemplate stringRedisTemplate) {
        return new RedisTenantConfigurationCache(stringRedisTemplate);
    }

    @Bean
    public TenantConfigurationRepository tenantConfigurationRepository(
            final TenantConfigurationReadRepository tenantConfigurationReadRepository,
            final TenantConfigurationCache tenantConfigurationCache) {
        return new TenantConfigurationRepositoryImpl(tenantConfigurationReadRepository,
                tenantConfigurationCache);
    }

    @Bean
    public TenantConfigurationService tenantConfigurationService(
            final TenantConfigurationRepository tenantConfigurationRepository) {
        return new TenantConfigurationServiceImpl(tenantConfigurationRepository);
    }

    @Bean
    public TenantConfigurationPort tenantConfigurationPort(
            final TenantConfigurationService tenantConfigurationService,
            final CurrentTenantService currentTenantService,
            final DepartmentConfigurationOverrideRepository departmentConfigurationOverrideRepository,
            @Lazy final CurrentUserApiService currentUserApiService) {
        return new TenantConfigurationPortImpl(tenantConfigurationService, currentTenantService,
                departmentConfigurationOverrideRepository, currentUserApiService,
                new CurrentShipmentConfigurationUpdater(tenantConfigurationService, currentTenantService));
    }

    @Bean
    public BaseRepository<DepartmentConfigurationOverrideEntity> departmentConfigurationOverrideEntityRepository(
            final EntityManager entityManager,
            final TenantContextProvider tenantContextProvider) {
        return new BaseRepository<>(entityManager, tenantContextProvider);
    }

    @Bean
    public DepartmentConfigurationOverrideRepository departmentConfigurationOverrideRepository(
            final BaseRepository<DepartmentConfigurationOverrideEntity> departmentConfigurationOverrideEntityRepository) {
        return new DepartmentConfigurationOverrideRepositoryImpl(departmentConfigurationOverrideEntityRepository,
                new DepartmentConfigurationOverrideMapper());
    }

    @Bean
    public TenantConfigurationServiceAdapter tenantConfigurationApiService(
            final TenantConfigurationPort tenantConfigurationPort) {
        return new TenantConfigurationServiceAdapter(tenantConfigurationPort);
    }
}
