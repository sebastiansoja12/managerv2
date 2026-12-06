package com.warehouse.returning.configuration;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.util.concurrent.atomic.AtomicBoolean;

import org.junit.jupiter.api.Test;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

import com.warehouse.returning.infrastructure.adapter.primary.security.JwtService;
import com.warehouse.returning.domain.vo.DecodedApiOperator;
import com.warehouse.returning.domain.vo.DepartmentId;
import com.warehouse.returning.domain.vo.UserId;
import com.warehouse.returning.infrastructure.adapter.secondary.exception.RestException;

import jakarta.servlet.http.Cookie;

class TenantMdcFilterTest {

    @Test
    void shouldAuthenticateRequestWithManagerAccessTokenCookie() throws Exception {
        final JwtService jwtService = mock(JwtService.class);
        final TenantMdcFilter filter = new TenantMdcFilter(jwtService, "AUTH-TOKEN");
        final MockHttpServletRequest request = new MockHttpServletRequest("GET", "/v1/api/returns/123");
        request.setCookies(new Cookie("AUTH-TOKEN", "access-token"));
        final MockHttpServletResponse response = new MockHttpServletResponse();
        final AtomicBoolean filterChainInvoked = new AtomicBoolean(false);
        when(jwtService.decodeJwt("access-token")).thenReturn(new DecodedApiOperator(
                new UserId(11L), new DepartmentId(1L), new com.warehouse.returning.domain.vo.OperatorId(10001L), "operator"));

        filter.doFilter(request, response, (servletRequest, servletResponse) -> filterChainInvoked.set(true));

        assertTrue(filterChainInvoked.get());
        assertEquals(200, response.getStatus());
    }

    @Test
    void shouldReturnUnauthorizedWhenAccessTokenCookieIsExpired() throws Exception {
        final JwtService jwtService = mock(JwtService.class);
        final TenantMdcFilter filter = new TenantMdcFilter(jwtService, "AUTH-TOKEN");
        final MockHttpServletRequest request = new MockHttpServletRequest("GET", "/v1/api/returns/123");
        request.setCookies(new Cookie("AUTH-TOKEN", "expired-token"));
        final MockHttpServletResponse response = new MockHttpServletResponse();
        final AtomicBoolean filterChainInvoked = new AtomicBoolean(false);
        when(jwtService.decodeJwt("expired-token")).thenThrow(new RestException(401, "Invalid or expired JWT token"));

        filter.doFilter(request, response, (servletRequest, servletResponse) -> filterChainInvoked.set(true));

        assertEquals(401, response.getStatus());
        assertFalse(filterChainInvoked.get());
    }

    @Test
    void shouldRejectCookieAuthenticatedChangeWithoutCsrfToken() throws Exception {
        final JwtService jwtService = mock(JwtService.class);
        final TenantMdcFilter filter = new TenantMdcFilter(jwtService, "AUTH-TOKEN");
        final MockHttpServletRequest request = new MockHttpServletRequest("POST", "/v1/api/returns");
        request.setCookies(new Cookie("AUTH-TOKEN", "access-token"), new Cookie("XSRF-TOKEN", "csrf"));
        final MockHttpServletResponse response = new MockHttpServletResponse();
        final AtomicBoolean filterChainInvoked = new AtomicBoolean(false);

        filter.doFilter(request, response, (servletRequest, servletResponse) -> filterChainInvoked.set(true));

        assertEquals(403, response.getStatus());
        assertFalse(filterChainInvoked.get());
    }

    @Test
    void shouldAcceptCookieAuthenticatedChangeWithMatchingCsrfToken() throws Exception {
        final JwtService jwtService = mock(JwtService.class);
        final TenantMdcFilter filter = new TenantMdcFilter(jwtService, "AUTH-TOKEN");
        final MockHttpServletRequest request = new MockHttpServletRequest("POST", "/v1/api/returns");
        request.setCookies(new Cookie("AUTH-TOKEN", "access-token"), new Cookie("XSRF-TOKEN", "csrf"));
        request.addHeader("X-XSRF-TOKEN", "csrf");
        final MockHttpServletResponse response = new MockHttpServletResponse();
        final AtomicBoolean filterChainInvoked = new AtomicBoolean(false);
        when(jwtService.decodeJwt("access-token")).thenReturn(new DecodedApiOperator(
                new UserId(11L), new DepartmentId(1L), new com.warehouse.returning.domain.vo.OperatorId(10001L), "operator"));

        filter.doFilter(request, response, (servletRequest, servletResponse) -> filterChainInvoked.set(true));

        assertTrue(filterChainInvoked.get());
    }

    @Test
    void shouldExposeAuthenticatedOperatorToSpringSecurityOnlyDuringRequest() throws Exception {
        final JwtService jwtService = mock(JwtService.class);
        final TenantMdcFilter filter = new TenantMdcFilter(jwtService, "AUTH-TOKEN");
        final MockHttpServletRequest request = new MockHttpServletRequest("GET", "/v1/api/returns/123");
        request.addHeader("Authorization", "Bearer access-token");
        final MockHttpServletResponse response = new MockHttpServletResponse();
        final DecodedApiOperator operator = new DecodedApiOperator(new UserId(11L), new DepartmentId(1L),
                new com.warehouse.returning.domain.vo.OperatorId(10001L), "operator");
        final AtomicBoolean authenticatedInChain = new AtomicBoolean(false);
        when(jwtService.decodeJwt("access-token")).thenReturn(operator);

        filter.doFilter(request, response, (servletRequest, servletResponse) -> authenticatedInChain.set(
                SecurityContextHolder.getContext().getAuthentication() != null
                        && SecurityContextHolder.getContext().getAuthentication().isAuthenticated()
                        && operator.equals(SecurityContextHolder.getContext().getAuthentication().getPrincipal())
                        && "access-token".equals(SecurityContextHolder.getContext().getAuthentication().getCredentials())));

        assertTrue(authenticatedInChain.get(), "operator should be authenticated inside the filter chain");
        assertEquals(null, SecurityContextHolder.getContext().getAuthentication(),
                "security context must be cleared after the request");
    }

    @Test
    void shouldLetHealthCheckThroughWithoutToken() throws Exception {
        final TenantMdcFilter filter = new TenantMdcFilter(mock(JwtService.class), "AUTH-TOKEN");
        final MockHttpServletRequest request = new MockHttpServletRequest("GET", "/v1/api/actuator/health");
        final MockHttpServletResponse response = new MockHttpServletResponse();
        final AtomicBoolean filterChainInvoked = new AtomicBoolean(false);

        filter.doFilter(request, response, (servletRequest, servletResponse) -> filterChainInvoked.set(true));

        assertTrue(filterChainInvoked.get());
    }
}
