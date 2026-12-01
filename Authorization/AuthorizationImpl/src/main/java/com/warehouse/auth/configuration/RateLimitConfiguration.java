package com.warehouse.auth.configuration;

import java.time.Clock;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import com.warehouse.auth.domain.service.LoginThrottle;
import com.warehouse.auth.infrastructure.adapter.primary.RequestRateLimitInterceptor;
import com.warehouse.auth.infrastructure.adapter.secondary.ratelimit.RedisAttemptLimiter;
import com.warehouse.auth.infrastructure.adapter.secondary.ratelimit.RedisRequestRateLimiter;
import com.warehouse.auth.infrastructure.adapter.secondary.ratelimit.RedisWindowCounter;
import com.warehouse.commonassets.security.InMemoryAttemptLimiter;
import com.warehouse.commonassets.security.InMemoryRequestRateLimiter;

@Configuration
public class RateLimitConfiguration {

    @Bean("auth.inMemoryLoginThrottle")
    @ConditionalOnProperty(name = "manager.redis.enabled", havingValue = "false", matchIfMissing = true)
    public LoginThrottle inMemoryLoginThrottle(final AuthProperties authProperties) {
        final AuthProperties.Login login = authProperties.getLogin();
        return new LoginThrottle(
                new InMemoryAttemptLimiter(login.getMaxFailedAttempts(), login.getLockDuration(), Clock.systemUTC()),
                new InMemoryAttemptLimiter(login.getMaxFailedAttemptsPerClient(), login.getLockDuration(),
                        Clock.systemUTC()));
    }

    @Bean("auth.redisLoginThrottle")
    @ConditionalOnProperty(name = "manager.redis.enabled", havingValue = "true")
    public LoginThrottle redisLoginThrottle(final AuthProperties authProperties,
                                            final StringRedisTemplate stringRedisTemplate) {
        final AuthProperties.Login login = authProperties.getLogin();
        final RedisWindowCounter counter = new RedisWindowCounter(stringRedisTemplate, login.getLockDuration());
        return new LoginThrottle(
                new RedisAttemptLimiter(counter, "auth:login:account:", login.getMaxFailedAttempts()),
                new RedisAttemptLimiter(counter, "auth:login:client:", login.getMaxFailedAttemptsPerClient()));
    }

    @Bean("auth.inMemoryRequestRateLimitInterceptor")
    @ConditionalOnProperty(name = "manager.redis.enabled", havingValue = "false", matchIfMissing = true)
    public RequestRateLimitInterceptor inMemoryRequestRateLimitInterceptor(final AuthProperties authProperties) {
        final AuthProperties.RateLimit rateLimit = authProperties.getRateLimit();
        return new RequestRateLimitInterceptor(
                new InMemoryRequestRateLimiter(rateLimit.getMaxAuthenticatedRequests(), rateLimit.getWindow(),
                        Clock.systemUTC()),
                new InMemoryRequestRateLimiter(rateLimit.getMaxAnonymousRequests(), rateLimit.getWindow(),
                        Clock.systemUTC()),
                rateLimit.getWindow());
    }

    @Bean("auth.redisRequestRateLimitInterceptor")
    @ConditionalOnProperty(name = "manager.redis.enabled", havingValue = "true")
    public RequestRateLimitInterceptor redisRequestRateLimitInterceptor(final AuthProperties authProperties,
                                                                        final StringRedisTemplate stringRedisTemplate) {
        final AuthProperties.RateLimit rateLimit = authProperties.getRateLimit();
        final RedisWindowCounter counter = new RedisWindowCounter(stringRedisTemplate, rateLimit.getWindow());
        return new RequestRateLimitInterceptor(
                new RedisRequestRateLimiter(counter, "ratelimit:", rateLimit.getMaxAuthenticatedRequests()),
                new RedisRequestRateLimiter(counter, "ratelimit:", rateLimit.getMaxAnonymousRequests()),
                rateLimit.getWindow());
    }

    @Bean
    @ConditionalOnProperty(name = "auth.rate-limit.enabled", havingValue = "true", matchIfMissing = true)
    public WebMvcConfigurer requestRateLimitWebMvcConfigurer(final RequestRateLimitInterceptor interceptor) {
        return new WebMvcConfigurer() {
            @Override
            public void addInterceptors(final InterceptorRegistry registry) {
                registry.addInterceptor(interceptor).order(Integer.MIN_VALUE);
            }
        };
    }
}
