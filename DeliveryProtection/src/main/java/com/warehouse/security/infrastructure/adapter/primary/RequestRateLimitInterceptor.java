package com.warehouse.security.infrastructure.adapter.primary;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.servlet.HandlerInterceptor;

import com.warehouse.security.domain.vo.UserContext;

import io.github.resilience4j.ratelimiter.RateLimiterRegistry;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

public class RequestRateLimitInterceptor implements HandlerInterceptor {

    private static final Logger log = LoggerFactory.getLogger(RequestRateLimitInterceptor.class);

    private final RateLimiterRegistry rateLimiterRegistry;

    public RequestRateLimitInterceptor(final RateLimiterRegistry rateLimiterRegistry) {
        this.rateLimiterRegistry = rateLimiterRegistry;
    }

    @Override
    public boolean preHandle(final HttpServletRequest request,
                             final HttpServletResponse response,
                             final Object handler) {
        final Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        final String key = authentication != null && authentication.getPrincipal() instanceof UserContext userContext
                ? "user-" + userContext.userId().value()
                : "ip-" + request.getRemoteAddr();
        if (this.rateLimiterRegistry.rateLimiter(key).acquirePermission()) {
            return true;
        }
        log.warn("Request rate limit exceeded for {} {}", request.getMethod(), request.getRequestURI());
        response.setStatus(HttpStatus.TOO_MANY_REQUESTS.value());
        response.setHeader(HttpHeaders.RETRY_AFTER,
                String.valueOf(this.rateLimiterRegistry.getDefaultConfig().getLimitRefreshPeriod().toSeconds()));
        return false;
    }
}
