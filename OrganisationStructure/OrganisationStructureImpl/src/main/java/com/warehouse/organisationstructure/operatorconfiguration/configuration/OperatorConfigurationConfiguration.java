package com.warehouse.organisationstructure.operatorconfiguration.configuration;

import com.warehouse.auth.CurrentOperatorService;
import com.warehouse.organisationstructure.operatorconfiguration.application.service.CurrentShipmentConfigurationUpdater;
import com.warehouse.auth.CurrentUserApiService;
import com.warehouse.organisationstructure.operatorconfiguration.application.port.primary.OperatorConfigurationPort;
import com.warehouse.organisationstructure.operatorconfiguration.application.port.primary.OperatorConfigurationPortImpl;
import com.warehouse.organisationstructure.operatorconfiguration.application.port.secondary.OperatorConfigurationRepository;
import com.warehouse.organisationstructure.operatorconfiguration.application.service.OperatorConfigurationService;
import com.warehouse.organisationstructure.operatorconfiguration.application.service.OperatorConfigurationServiceImpl;
import com.warehouse.organisationstructure.operatorconfiguration.infrastructure.adapter.primary.OperatorConfigurationServiceAdapter;
import com.warehouse.organisationstructure.operatorconfiguration.infrastructure.adapter.secondary.OperatorConfigurationReadRepository;
import com.warehouse.organisationstructure.operatorconfiguration.infrastructure.adapter.secondary.OperatorConfigurationRepositoryImpl;
import com.warehouse.organisationstructure.operatorconfiguration.infrastructure.adapter.secondary.cache.NoOpOperatorConfigurationCache;
import com.warehouse.organisationstructure.operatorconfiguration.infrastructure.adapter.secondary.cache.OperatorConfigurationCache;
import com.warehouse.organisationstructure.operatorconfiguration.infrastructure.adapter.secondary.cache.RedisOperatorConfigurationCache;
import com.warehouse.commonassets.repository.BaseRepository;
import com.warehouse.commonassets.repository.OperatorContextProvider;
import com.warehouse.organisationstructure.operatorconfiguration.application.port.secondary.DepartmentConfigurationOverrideRepository;
import com.warehouse.organisationstructure.operatorconfiguration.infrastructure.adapter.secondary.DepartmentConfigurationOverrideRepositoryImpl;
import com.warehouse.organisationstructure.operatorconfiguration.infrastructure.adapter.secondary.entity.DepartmentConfigurationOverrideEntity;
import com.warehouse.organisationstructure.operatorconfiguration.infrastructure.adapter.secondary.mapper.DepartmentConfigurationOverrideMapper;
import jakarta.persistence.EntityManager;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Lazy;
import org.springframework.data.redis.core.StringRedisTemplate;

@Configuration
public class OperatorConfigurationConfiguration {

    @Bean("organisationstructure.noOpOperatorConfigurationCache")
    @ConditionalOnProperty(name = "manager.redis.enabled", havingValue = "false", matchIfMissing = true)
    public OperatorConfigurationCache noOpOperatorConfigurationCache() {
        return new NoOpOperatorConfigurationCache();
    }

    @Bean("organisationstructure.redisOperatorConfigurationCache")
    @ConditionalOnProperty(name = "manager.redis.enabled", havingValue = "true")
    public OperatorConfigurationCache redisOperatorConfigurationCache(final StringRedisTemplate stringRedisTemplate) {
        return new RedisOperatorConfigurationCache(stringRedisTemplate);
    }

    @Bean
    public OperatorConfigurationRepository operatorConfigurationRepository(
            final OperatorConfigurationReadRepository operatorConfigurationReadRepository,
            final OperatorConfigurationCache operatorConfigurationCache) {
        return new OperatorConfigurationRepositoryImpl(operatorConfigurationReadRepository,
                operatorConfigurationCache);
    }

    @Bean
    public OperatorConfigurationService operatorConfigurationService(
            final OperatorConfigurationRepository operatorConfigurationRepository) {
        return new OperatorConfigurationServiceImpl(operatorConfigurationRepository);
    }

    @Bean
    public OperatorConfigurationPort operatorConfigurationPort(
            final OperatorConfigurationService operatorConfigurationService,
            final CurrentOperatorService currentOperatorService,
            final DepartmentConfigurationOverrideRepository departmentConfigurationOverrideRepository,
            @Lazy final CurrentUserApiService currentUserApiService) {
        return new OperatorConfigurationPortImpl(operatorConfigurationService, currentOperatorService,
                departmentConfigurationOverrideRepository, currentUserApiService,
                new CurrentShipmentConfigurationUpdater(operatorConfigurationService, currentOperatorService));
    }

    @Bean
    public BaseRepository<DepartmentConfigurationOverrideEntity> departmentConfigurationOverrideEntityRepository(
            final EntityManager entityManager,
            final OperatorContextProvider operatorContextProvider) {
        return new BaseRepository<>(entityManager, operatorContextProvider);
    }

    @Bean
    public DepartmentConfigurationOverrideRepository departmentConfigurationOverrideRepository(
            final BaseRepository<DepartmentConfigurationOverrideEntity> departmentConfigurationOverrideEntityRepository) {
        return new DepartmentConfigurationOverrideRepositoryImpl(departmentConfigurationOverrideEntityRepository,
                new DepartmentConfigurationOverrideMapper());
    }

    @Bean
    public OperatorConfigurationServiceAdapter operatorConfigurationApiService(
            final OperatorConfigurationPort operatorConfigurationPort) {
        return new OperatorConfigurationServiceAdapter(operatorConfigurationPort);
    }
}
