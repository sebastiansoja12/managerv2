package com.warehouse.security;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Duration;
import java.util.List;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;

import com.warehouse.deliveryprotection.identificator.DepartmentId;
import com.warehouse.deliveryprotection.identificator.OperatorId;
import com.warehouse.deliveryprotection.identificator.UserId;
import com.warehouse.security.domain.vo.UserContext;
import com.warehouse.security.infrastructure.adapter.primary.RequestRateLimitInterceptor;

import io.github.resilience4j.ratelimiter.RateLimiterConfig;
import io.github.resilience4j.ratelimiter.RateLimiterRegistry;

class RequestRateLimitInterceptorTest {

    private final RequestRateLimitInterceptor interceptor =
            new RequestRateLimitInterceptor(RateLimiterRegistry.of(RateLimiterConfig.custom()
                    .limitForPeriod(2)
                    .limitRefreshPeriod(Duration.ofHours(1))
                    .timeoutDuration(Duration.ZERO)
                    .build()));

    @AfterEach
    void clearSecurityContext() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void shouldRejectRequestWhenUserExceedsLimit() {
        authenticate(new UserId(11L));
        interceptor.preHandle(new MockHttpServletRequest(), new MockHttpServletResponse(), new Object());
        interceptor.preHandle(new MockHttpServletRequest(), new MockHttpServletResponse(), new Object());
        final MockHttpServletResponse response = new MockHttpServletResponse();

        final boolean allowed = interceptor.preHandle(new MockHttpServletRequest(), response, new Object());

        assertThat(allowed).isFalse();
        assertThat(response.getStatus()).isEqualTo(HttpStatus.TOO_MANY_REQUESTS.value());
        assertThat(response.getHeader(HttpHeaders.RETRY_AFTER)).isEqualTo("3600");
    }

    @Test
    void shouldLimitEachUserSeparately() {
        authenticate(new UserId(11L));
        interceptor.preHandle(new MockHttpServletRequest(), new MockHttpServletResponse(), new Object());
        interceptor.preHandle(new MockHttpServletRequest(), new MockHttpServletResponse(), new Object());
        authenticate(new UserId(12L));

        final boolean allowed = interceptor.preHandle(new MockHttpServletRequest(), new MockHttpServletResponse(),
                new Object());

        assertThat(allowed).isTrue();
    }

    @Test
    void shouldLimitAnonymousRequestsByClientAddress() {
        final MockHttpServletRequest request = new MockHttpServletRequest();
        request.setRemoteAddr("10.0.0.1");
        interceptor.preHandle(request, new MockHttpServletResponse(), new Object());
        interceptor.preHandle(request, new MockHttpServletResponse(), new Object());

        final boolean allowed = interceptor.preHandle(request, new MockHttpServletResponse(), new Object());

        assertThat(allowed).isFalse();
    }

    private void authenticate(final UserId userId) {
        SecurityContextHolder.getContext().setAuthentication(UsernamePasswordAuthenticationToken.authenticated(
                new UserContext(userId, new OperatorId(7L), new DepartmentId(5L)), null, List.of()));
    }
}
