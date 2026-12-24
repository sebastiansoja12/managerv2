package com.warehouse.auth.infrastructure.adapter.secondary.cache;

import com.warehouse.auth.infrastructure.adapter.secondary.cache.TenantAccessCache.CachedSessionRevocation;
import com.warehouse.commonassets.identificator.TenantId;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.redis.RedisConnectionFailureException;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ValueOperations;

import java.time.Duration;
import java.time.Instant;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RedisTenantAccessCacheTest {

    private static final TenantId TENANT_ID = TenantId.of(7L);
    private static final Instant REVOKED_AT = Instant.parse("2026-11-02T08:00:00Z");

    @Mock
    private StringRedisTemplate redisTemplate;

    @Mock
    private ValueOperations<String, String> valueOperations;

    private RedisTenantAccessCache cache;

    @BeforeEach
    void setUp() {
        when(redisTemplate.opsForValue()).thenReturn(valueOperations);
        cache = new RedisTenantAccessCache(redisTemplate);
    }

    @Test
    void shouldStoreSessionRevocationAsEpochMillisWithTtl() {
        cache.putSessionRevocation(TENANT_ID, new CachedSessionRevocation(REVOKED_AT));

        verify(valueOperations).set("auth:tenant:7:sessions-revoked-at", String.valueOf(REVOKED_AT.toEpochMilli()),
                RedisTenantAccessCache.SESSION_REVOCATION_TTL);
    }

    @Test
    void shouldReadSessionRevocation() {
        when(valueOperations.get("auth:tenant:7:sessions-revoked-at"))
                .thenReturn(String.valueOf(REVOKED_AT.toEpochMilli()));

        assertThat(cache.findSessionRevocation(TENANT_ID))
                .contains(new CachedSessionRevocation(REVOKED_AT));
    }

    @Test
    void shouldCacheMissingRevocationAsNotRevoked() {
        cache.putSessionRevocation(TENANT_ID, CachedSessionRevocation.of(Optional.empty()));
        when(valueOperations.get("auth:tenant:7:sessions-revoked-at"))
                .thenReturn(RedisTenantAccessCache.NOT_REVOKED);

        verify(valueOperations).set("auth:tenant:7:sessions-revoked-at", RedisTenantAccessCache.NOT_REVOKED,
                RedisTenantAccessCache.SESSION_REVOCATION_TTL);
        assertThat(cache.findSessionRevocation(TENANT_ID))
                .hasValueSatisfying(revocation -> assertThat(revocation.asOptional()).isEmpty());
    }

    @Test
    void shouldStoreAndReadTenantStatus() {
        cache.putTenantActive(TENANT_ID, false);
        when(valueOperations.get("auth:tenant:7:active")).thenReturn("false");

        verify(valueOperations).set("auth:tenant:7:active", "false", RedisTenantAccessCache.TENANT_STATUS_TTL);
        assertThat(cache.findTenantActive(TENANT_ID)).contains(false);
    }

    @Test
    void shouldFallBackToMissWhenRedisIsUnavailable() {
        when(valueOperations.get(anyString())).thenThrow(new RedisConnectionFailureException("down"));

        assertThat(cache.findSessionRevocation(TENANT_ID)).isEmpty();
        assertThat(cache.findTenantActive(TENANT_ID)).isEmpty();
    }

    @Test
    void shouldIgnoreWriteFailures() {
        doThrow(new RedisConnectionFailureException("down"))
                .when(valueOperations).set(anyString(), anyString(), any(Duration.class));

        cache.putTenantActive(TENANT_ID, true);
    }
}
