package com.warehouse.returning;

import java.util.List;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;

import com.warehouse.returning.domain.vo.DecodedApiTenant;
import com.warehouse.returning.domain.vo.DepartmentId;
import com.warehouse.returning.domain.vo.TenantId;
import com.warehouse.returning.domain.vo.UserId;

public final class AuthenticatedCaller {

    public static final String ACCESS_TOKEN = "caller-token";

    private AuthenticatedCaller() {
    }

    public static void authenticate(final TenantId tenantId) {
        final SecurityContext securityContext = SecurityContextHolder.createEmptyContext();
        securityContext.setAuthentication(UsernamePasswordAuthenticationToken.authenticated(
                new DecodedApiTenant(new UserId(1L), new DepartmentId(1L), tenantId, "tenant"), ACCESS_TOKEN,
                List.of()));
        SecurityContextHolder.setContext(securityContext);
    }

    public static void clear() {
        SecurityContextHolder.clearContext();
    }
}
