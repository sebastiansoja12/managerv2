package com.warehouse.organisationstructure.tenantconfiguration.infrastructure.adapter.secondary.cache;

import com.fasterxml.jackson.annotation.JsonAutoDetect.Visibility;
import com.warehouse.commonassets.identificator.TenantId;
import com.warehouse.organisationstructure.tenantconfiguration.domain.vo.TenantConfiguration;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataAccessException;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.DeserializationFeature;
import tools.jackson.databind.json.JsonMapper;

import java.time.Duration;
import java.util.Optional;

public class RedisTenantConfigurationCache implements TenantConfigurationCache {

    private static final Logger log = LoggerFactory.getLogger(RedisTenantConfigurationCache.class);

    static final Duration CONFIGURATION_TTL = Duration.ofMinutes(10);

    static final JsonMapper JSON_MAPPER = JsonMapper.builder()
            .changeDefaultVisibility(visibility -> visibility
                    .withFieldVisibility(Visibility.ANY)
                    .withGetterVisibility(Visibility.NONE)
                    .withIsGetterVisibility(Visibility.NONE)
                    .withSetterVisibility(Visibility.NONE)
                    .withCreatorVisibility(Visibility.ANY))
            .disable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES)
            .build();

    private final StringRedisTemplate redisTemplate;

    public RedisTenantConfigurationCache(final StringRedisTemplate redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    @Override
    public Optional<TenantConfiguration> find(final TenantId tenantId) {
        final String key = key(tenantId);
        try {
            return Optional.ofNullable(redisTemplate.opsForValue().get(key))
                    .map(value -> JSON_MAPPER.readValue(value, TenantConfiguration.class));
        } catch (final JacksonException exception) {
            log.warn("Cached tenant configuration {} could not be read, evicting it: {}", key,
                    exception.getMessage());
            evict(tenantId);
            return Optional.empty();
        } catch (final DataAccessException exception) {
            log.warn("Redis tenant configuration cache read failed, falling back to database: {}",
                    exception.getMessage());
            return Optional.empty();
        }
    }

    @Override
    public void put(final TenantId tenantId, final TenantConfiguration configuration) {
        try {
            redisTemplate.opsForValue().set(key(tenantId), JSON_MAPPER.writeValueAsString(configuration),
                    CONFIGURATION_TTL);
        } catch (final JacksonException | DataAccessException exception) {
            log.warn("Redis tenant configuration cache write failed: {}", exception.getMessage());
        }
    }

    @Override
    public void evict(final TenantId tenantId) {
        delete(tenantId);
        if (TransactionSynchronizationManager.isSynchronizationActive()) {
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                @Override
                public void afterCompletion(final int status) {
                    delete(tenantId);
                }
            });
        }
    }

    static String key(final TenantId tenantId) {
        return "organisation:tenant:" + tenantId.value() + ":configuration:v2";
    }

    private void delete(final TenantId tenantId) {
        try {
            redisTemplate.delete(key(tenantId));
        } catch (final DataAccessException exception) {
            log.warn("Redis tenant configuration cache eviction failed: {}", exception.getMessage());
        }
    }
}
