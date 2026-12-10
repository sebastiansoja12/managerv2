package com.warehouse.security.configuration;

import java.time.Duration;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import com.warehouse.jwtsecurity.AccessTokenPrincipalMapper;
import com.warehouse.jwtsecurity.JwtSecurityConfiguration;
import com.warehouse.jwtsecurity.StatelessJwtSecurity;
import com.warehouse.security.infrastructure.adapter.primary.RequestRateLimitInterceptor;
import com.warehouse.security.infrastructure.adapter.primary.mapper.AccessTokenClaimsMapper;

import io.github.resilience4j.ratelimiter.RateLimiterConfig;
import io.github.resilience4j.ratelimiter.RateLimiterRegistry;

@Configuration
@Import(JwtSecurityConfiguration.class)
public class SecurityConfiguration {

    @Bean
    public AccessTokenPrincipalMapper accessTokenPrincipalMapper() {
        return new AccessTokenClaimsMapper();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(final HttpSecurity http,
                                                   final StatelessJwtSecurity statelessJwtSecurity) {
        statelessJwtSecurity.apply(http)
                .authorizeHttpRequests(requests -> requests
                        .requestMatchers("/actuator/health", "/actuator/health/**", "/actuator/info").permitAll()
                        .anyRequest().authenticated());
        return http.build();
    }

    @Bean
    public RequestRateLimitInterceptor requestRateLimitInterceptor(
            @Value("${ratelimit.max-requests:60}") final int maxRequests,
            @Value("${ratelimit.window:PT1M}") final Duration window) {
        return new RequestRateLimitInterceptor(RateLimiterRegistry.of(RateLimiterConfig.custom()
                .limitForPeriod(maxRequests)
                .limitRefreshPeriod(window)
                .timeoutDuration(Duration.ZERO)
                .build()));
    }

    @Bean
    public WebMvcConfigurer requestRateLimitConfigurer(final RequestRateLimitInterceptor requestRateLimitInterceptor) {
        return new WebMvcConfigurer() {
            @Override
            public void addInterceptors(final InterceptorRegistry registry) {
                registry.addInterceptor(requestRateLimitInterceptor);
            }
        };
    }
}
