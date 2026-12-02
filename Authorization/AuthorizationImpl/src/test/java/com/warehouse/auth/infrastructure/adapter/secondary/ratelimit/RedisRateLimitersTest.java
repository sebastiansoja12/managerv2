package com.warehouse.auth.infrastructure.adapter.secondary.ratelimit;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.Duration;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.redis.RedisConnectionFailureException;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ValueOperations;
import org.springframework.data.redis.core.script.RedisScript;

@ExtendWith(MockitoExtension.class)
class RedisRateLimitersTest {

    @Mock
    private StringRedisTemplate redisTemplate;

    @Mock
    private ValueOperations<String, String> valueOperations;

    private RedisWindowCounter counter;

    @BeforeEach
    void setUp() {
        counter = new RedisWindowCounter(redisTemplate, Duration.ofSeconds(10));
    }

    @Test
    @SuppressWarnings("unchecked")
    void shouldRejectRequestWhenCounterExceedsLimit() {
        when(redisTemplate.execute(any(RedisScript.class), eq(List.of("ratelimit:user:jan")), eq("10000")))
                .thenReturn(2L, 3L);
        final RedisRequestRateLimiter limiter = new RedisRequestRateLimiter(counter, "ratelimit:", 2);

        assertThat(limiter.tryAcquire("user:jan")).isTrue();
        assertThat(limiter.tryAcquire("user:jan")).isFalse();
    }

    @Test
    @SuppressWarnings("unchecked")
    void shouldAllowRequestWhenRedisIsUnavailable() {
        when(redisTemplate.execute(any(RedisScript.class), anyList(), anyString()))
                .thenThrow(new RedisConnectionFailureException("down"));
        final RedisRequestRateLimiter limiter = new RedisRequestRateLimiter(counter, "ratelimit:", 1);

        assertThat(limiter.tryAcquire("ip:10.0.0.1")).isTrue();
    }

    @Test
    void shouldBlockAttemptsAtLimitAndResetByDeletingKey() {
        when(redisTemplate.opsForValue()).thenReturn(valueOperations);
        when(valueOperations.get("auth:login:account:user:jan")).thenReturn("10");
        final RedisAttemptLimiter limiter = new RedisAttemptLimiter(counter, "auth:login:account:", 10);

        assertThat(limiter.isBlocked("user:jan")).isTrue();

        limiter.reset("user:jan");
        verify(redisTemplate).delete("auth:login:account:user:jan");
    }

    @Test
    void shouldNotBlockWhenNoAttemptsRecorded() {
        when(redisTemplate.opsForValue()).thenReturn(valueOperations);
        when(valueOperations.get("auth:login:client:10.0.0.1")).thenReturn(null);
        final RedisAttemptLimiter limiter = new RedisAttemptLimiter(counter, "auth:login:client:", 100);

        assertThat(limiter.isBlocked("10.0.0.1")).isFalse();
    }
}
