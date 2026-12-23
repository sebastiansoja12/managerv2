package com.warehouse.returning.infrastructure.adapter.secondary.security;

import com.warehouse.returning.domain.vo.DecodedApiTenant;
import com.warehouse.returning.domain.vo.TenantId;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.Optional;

public class CurrentUserService {

    public DecodedApiTenant currentTenant() {
        return Optional.ofNullable(SecurityContextHolder.getContext().getAuthentication())
                .filter(Authentication::isAuthenticated)
                .map(Authentication::getPrincipal)
                .filter(DecodedApiTenant.class::isInstance)
                .map(DecodedApiTenant.class::cast)
                .filter(tenant -> tenant.tenantId() != null)
                .orElseThrow(() -> new IllegalArgumentException("Tenant ID is required"));
    }

    public TenantId currentTenantId() {
        return currentTenant().tenantId();
    }

    public Optional<String> accessToken() {
        return Optional.ofNullable(SecurityContextHolder.getContext().getAuthentication())
                .filter(Authentication::isAuthenticated)
                .map(Authentication::getCredentials)
                .filter(String.class::isInstance)
                .map(String.class::cast);
    }
}
