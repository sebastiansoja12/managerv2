package com.warehouse.auth.infrastructure.adapter.secondary.cache;

import com.warehouse.commonassets.identificator.TenantId;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataAccessException;
import org.springframework.data.redis.core.StringRedisTemplate;

import java.time.Duration;
import java.time.Instant;
import java.util.Optional;
import java.util.function.Supplier;

public class RedisTenantAccessCache implements TenantAccessCache {

    private static final Logger log = LoggerFactory.getLogger(RedisTenantAccessCache.class);

    static final Duration SESSION_REVOCATION_TTL = Duration.ofMinutes(1);

    static final Duration TENANT_STATUS_TTL = Duration.ofSeconds(15);

    static final String NOT_REVOKED = "none";

    private final StringRedisTemplate redisTemplate;

    public RedisTenantAccessCache(final StringRedisTemplate redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    @Override
    public Optional<CachedSessionRevocation> findSessionRevocation(final TenantId tenantId) {
        return read(() -> Optional.ofNullable(redisTemplate.opsForValue().get(sessionRevocationKey(tenantId)))
                .map(value -> new CachedSessionRevocation(NOT_REVOKED.equals(value)
                        ? null
                        : Instant.ofEpochMilli(Long.parseLong(value)))));
    }

    @Override
    public void putSessionRevocation(final TenantId tenantId, final CachedSessionRevocation revocation) {
        final String value = revocation.asOptional()
                .map(revokedAt -> String.valueOf(revokedAt.toEpochMilli()))
                .orElse(NOT_REVOKED);
        write(() -> redisTemplate.opsForValue().set(sessionRevocationKey(tenantId), value, SESSION_REVOCATION_TTL));
    }

    @Override
    public Optional<Boolean> findTenantActive(final TenantId tenantId) {
        return read(() -> Optional.ofNullable(redisTemplate.opsForValue().get(tenantStatusKey(tenantId)))
                .map(Boolean::parseBoolean));
    }

    @Override
    public void putTenantActive(final TenantId tenantId, final boolean active) {
        write(() -> redisTemplate.opsForValue().set(tenantStatusKey(tenantId), String.valueOf(active),
                TENANT_STATUS_TTL));
    }

    static String sessionRevocationKey(final TenantId tenantId) {
        return "auth:tenant:" + tenantId.value() + ":sessions-revoked-at";
    }

    static String tenantStatusKey(final TenantId tenantId) {
        return "auth:tenant:" + tenantId.value() + ":active";
    }

    private <T> Optional<T> read(final Supplier<Optional<T>> operation) {
        try {
            return operation.get();
        } catch (final DataAccessException | NumberFormatException exception) {
            log.warn("Redis tenant access cache read failed, falling back to database: {}", exception.getMessage());
            return Optional.empty();
        }
    }

    private void write(final Runnable operation) {
        try {
            operation.run();
        } catch (final DataAccessException exception) {
            log.warn("Redis tenant access cache write failed: {}", exception.getMessage());
        }
    }
}
