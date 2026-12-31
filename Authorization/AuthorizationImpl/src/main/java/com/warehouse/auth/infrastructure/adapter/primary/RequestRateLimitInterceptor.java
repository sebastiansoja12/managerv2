package com.warehouse.auth.infrastructure.adapter.primary;

import java.time.Duration;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.servlet.HandlerInterceptor;

import com.warehouse.commonassets.exception.ProblemCode;
import com.warehouse.commonassets.exception.ProblemDetailsException;
import com.warehouse.commonassets.security.RequestRateLimiter;
import com.warehouse.commonassets.publicapi.PublicApi;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

public class RequestRateLimitInterceptor implements HandlerInterceptor {

    private static final Logger log = LoggerFactory.getLogger(RequestRateLimitInterceptor.class);

    private final RequestRateLimiter authenticatedLimiter;

    private final RequestRateLimiter anonymousLimiter;

    private final Duration window;

    public RequestRateLimitInterceptor(final RequestRateLimiter authenticatedLimiter,
                                       final RequestRateLimiter anonymousLimiter,
                                       final Duration window) {
        this.authenticatedLimiter = authenticatedLimiter;
        this.anonymousLimiter = anonymousLimiter;
        this.window = window;
    }

    @Override
    public boolean preHandle(final HttpServletRequest request,
                             final HttpServletResponse response,
                             final Object handler) {
        final Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        final boolean authenticated = authentication != null
                && authentication.isAuthenticated()
                && !(authentication instanceof AnonymousAuthenticationToken);
        final boolean allowed = authenticated
                ? authenticatedLimiter.tryAcquire("user:" + authentication.getName())
                : anonymousLimiter.tryAcquire("ip:" + request.getRemoteAddr());
        if (allowed) {
            return true;
        }
        log.warn("Request rate limit exceeded for {} {}", request.getMethod(), request.getRequestURI());
        response.setStatus(HttpStatus.TOO_MANY_REQUESTS.value());
        response.setHeader(HttpHeaders.RETRY_AFTER, String.valueOf(Math.max(1, window.toSeconds())));
        response.setHeader(HttpHeaders.CACHE_CONTROL, "no-store");
        if (PublicApi.isPublicApi(request)) {
            throw new ProblemDetailsException(ProblemCode.RATE_LIMIT, HttpStatus.TOO_MANY_REQUESTS.value(),
                    "Too many requests. Try again later");
        }
        return false;
    }
}
