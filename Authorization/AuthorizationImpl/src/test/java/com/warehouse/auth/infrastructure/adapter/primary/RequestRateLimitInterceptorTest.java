package com.warehouse.auth.infrastructure.adapter.primary;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.Clock;
import java.time.Duration;
import java.util.List;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;

import com.warehouse.commonassets.exception.ProblemCode;
import com.warehouse.commonassets.exception.ProblemDetailsException;
import com.warehouse.commonassets.security.InMemoryRequestRateLimiter;

class RequestRateLimitInterceptorTest {

    private static final Duration WINDOW = Duration.ofSeconds(10);

    private final RequestRateLimitInterceptor interceptor = new RequestRateLimitInterceptor(
            new InMemoryRequestRateLimiter(2, WINDOW, Clock.systemUTC()),
            new InMemoryRequestRateLimiter(1, WINDOW, Clock.systemUTC()),
            WINDOW);

    @AfterEach
    void clearContext() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void shouldReturnTooManyRequestsWhenAnonymousClientExceedsLimit() {
        SecurityContextHolder.getContext().setAuthentication(new AnonymousAuthenticationToken("key", "anonymousUser",
                List.of(new SimpleGrantedAuthority("ROLE_ANONYMOUS"))));

        assertThat(interceptor.preHandle(request("10.0.0.1"), new MockHttpServletResponse(), new Object())).isTrue();
        final MockHttpServletResponse rejected = new MockHttpServletResponse();
        assertThat(interceptor.preHandle(request("10.0.0.1"), rejected, new Object())).isFalse();

        assertThat(rejected.getStatus()).isEqualTo(429);
        assertThat(rejected.getHeader("Retry-After")).isEqualTo("10");
        assertThat(interceptor.preHandle(request("10.0.0.2"), new MockHttpServletResponse(), new Object())).isTrue();
    }

    @Test
    void shouldLimitAuthenticatedUserIndependentlyOfClientAddress() {
        SecurityContextHolder.getContext().setAuthentication(UsernamePasswordAuthenticationToken.authenticated("jan",
                null, List.of()));

        assertThat(interceptor.preHandle(request("10.0.0.1"), new MockHttpServletResponse(), new Object())).isTrue();
        assertThat(interceptor.preHandle(request("10.0.0.2"), new MockHttpServletResponse(), new Object())).isTrue();
        assertThat(interceptor.preHandle(request("10.0.0.3"), new MockHttpServletResponse(), new Object())).isFalse();
    }

    @Test
    void shouldReportExceededLimitAsProblemInPublicApi() {
        final MockHttpServletRequest request = new MockHttpServletRequest("GET", "/external/v1/payments/TRK-1");
        final MockHttpServletResponse rejected = new MockHttpServletResponse();
        interceptor.preHandle(request, new MockHttpServletResponse(), new Object());

        assertThatThrownBy(() -> interceptor.preHandle(request, rejected, new Object()))
                .isInstanceOfSatisfying(ProblemDetailsException.class,
                        exception -> assertThat(exception.getCode()).isEqualTo(ProblemCode.RATE_LIMIT));
        assertThat(rejected.getHeader("Retry-After")).isEqualTo("10");
    }

    private MockHttpServletRequest request(final String remoteAddress) {
        final MockHttpServletRequest request = new MockHttpServletRequest("GET", "/shipments");
        request.setRemoteAddr(remoteAddress);
        return request;
    }
}
