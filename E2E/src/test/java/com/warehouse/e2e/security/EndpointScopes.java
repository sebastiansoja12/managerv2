package com.warehouse.e2e.security;

import java.util.List;

import org.springframework.util.AntPathMatcher;

import com.warehouse.e2e.security.EndpointInventory.Endpoint;

public final class EndpointScopes {

    private static final AntPathMatcher PATH_MATCHER = new AntPathMatcher();

    private static final List<String> PUBLIC_PATTERNS = List.of(
            "/auth/login",
            "/auth/refresh",
            "/auth/logout",
            "/auth/csrf",
            "/auth/invitations/**",
            "/platform/auth/login",
            "/platform/auth/refresh",
            "/platform/auth/logout",
            "/billing/webhooks/stripe",
            "/maintenance/**",
            "/reroutes/**",
            "/public/return-requests/**",
            "/ws/**",
            "/swagger-ui/**",
            "/swagger-ui.html",
            "/swagger-resources/**",
            "/v3/api-docs",
            "/v3/api-docs.yaml",
            "/v3/api-docs/**",
            "/webjars/**",
            "/error"
    );

    private static final List<String> PUBLIC_ENDPOINTS = List.of(
            "POST /internal/device-activations"
    );

    private static final List<String> PLATFORM_OWNER_PATTERNS = List.of(
            "/platform/**",
            "/operators",
            "/operators/**",
            "/admin/async-jobs/**"
    );

    private static final List<String> NON_SESSION_PATTERNS = List.of(
            "/mcp/**",
            "/external/**",
            "/internal/**",
            "/departments/read-sync/**"
    );

    private static final List<String> SERVICES_OUTSIDE_E2E_PATTERNS = List.of(
            "/pallets",
            "/pallets/**"
    );

    private static final List<String> ALLOWED_WITHOUT_ACCESS_RULE = List.of(
            "GET /devices/current-user",
            "POST /devices/current-user/sessions",
            "DELETE /devices/current-user/sessions",
            "POST /devices/current-user/pairing-codes",
            "GET /operator-configurations",
            "GET /operator-configurations/**",
            "POST /billing/dev/fake-gateway/**"
    );

    private EndpointScopes() {
    }

    public static boolean isPublic(final Endpoint endpoint) {
        return PUBLIC_ENDPOINTS.contains(endpoint.method() + " " + endpoint.pattern())
                || matches(PUBLIC_PATTERNS, endpoint);
    }

    public static boolean isPlatformOwnerOnly(final Endpoint endpoint) {
        return !isPublic(endpoint) && matches(PLATFORM_OWNER_PATTERNS, endpoint);
    }

    public static boolean isOrganizationSession(final Endpoint endpoint) {
        return !isPublic(endpoint) && !isPlatformOwnerOnly(endpoint) && !matches(NON_SESSION_PATTERNS, endpoint);
    }

    public static boolean dependsOnServiceOutsideE2E(final Endpoint endpoint) {
        return matches(SERVICES_OUTSIDE_E2E_PATTERNS, endpoint);
    }

    public static boolean isAllowedWithoutAccessRule(final Endpoint endpoint) {
        return ALLOWED_WITHOUT_ACCESS_RULE.stream().anyMatch(rule -> {
            final String[] methodAndPattern = rule.split(" ", 2);
            return methodAndPattern[0].equals(endpoint.method())
                    && PATH_MATCHER.match(methodAndPattern[1], endpoint.samplePath());
        });
    }

    private static boolean matches(final List<String> patterns, final Endpoint endpoint) {
        return patterns.stream().anyMatch(pattern -> PATH_MATCHER.match(pattern, endpoint.samplePath()));
    }
}
