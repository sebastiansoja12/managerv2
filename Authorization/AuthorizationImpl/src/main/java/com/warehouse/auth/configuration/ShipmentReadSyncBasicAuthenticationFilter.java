package com.warehouse.auth.configuration;

import com.warehouse.auth.domain.service.LoginThrottle;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import com.warehouse.auth.infrastructure.adapter.secondary.UserReadRepository;
import com.warehouse.auth.infrastructure.adapter.secondary.entity.RolePermissionEntity;
import com.warehouse.auth.infrastructure.adapter.secondary.entity.UserEntity;
import com.warehouse.commonassets.enumeration.UserPermission;
import com.warehouse.commonassets.model.UsernameTenantPasswordAuthenticationToken;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Component
public class ShipmentReadSyncBasicAuthenticationFilter extends OncePerRequestFilter {

    private static final String ENDPOINT_PREFIX = "/internal/shipments/read-sync/";
    private static final String BASIC_PREFIX = "Basic ";

    private final UserReadRepository userReadRepository;
    private static final String LOGIN_SCOPE = "user";

    private final PasswordEncoder passwordEncoder;
    private final LoginThrottle loginThrottle;

    public ShipmentReadSyncBasicAuthenticationFilter(final UserReadRepository userReadRepository,
                                                     final PasswordEncoder passwordEncoder,
                                                     final LoginThrottle loginThrottle) {
        this.userReadRepository = userReadRepository;
        this.passwordEncoder = passwordEncoder;
        this.loginThrottle = loginThrottle;
    }

    @Override
    protected void doFilterInternal(final HttpServletRequest request,
                                    final HttpServletResponse response,
                                    final FilterChain filterChain) throws ServletException, IOException {
        Objects.requireNonNull(request, "request is marked non-null but is null");
        Objects.requireNonNull(response, "response is marked non-null but is null");
        Objects.requireNonNull(filterChain, "filterChain is marked non-null but is null");
        final String authorization = request.getHeader(HttpHeaders.AUTHORIZATION);
        if (authorization == null || !authorization.startsWith(BASIC_PREFIX)) {
            unauthorized(response);
            return;
        }

        final BasicCredentials credentials = decode(authorization);
        final String clientAddress = request.getRemoteAddr();
        if (loginThrottle.isBlocked(LOGIN_SCOPE, credentials.username(), clientAddress)) {
            response.setStatus(HttpStatus.TOO_MANY_REQUESTS.value());
            return;
        }
        final UserEntity user = userReadRepository.findByUsername(credentials.username())
                .filter(foundUser -> passwordEncoder.matches(credentials.password(), foundUser.getPassword()))
                .filter(this::hasRefreshPermission)
                .orElse(null);

        if (user == null) {
            loginThrottle.recordFailure(LOGIN_SCOPE, credentials.username(), clientAddress);
            unauthorized(response);
            return;
        }
        loginThrottle.recordSuccess(LOGIN_SCOPE, credentials.username());

        final SecurityContext context = SecurityContextHolder.createEmptyContext();
        context.setAuthentication(new UsernameTenantPasswordAuthenticationToken(
                user.getUserId(),
                user.operatorId(),
                null,
                user.getPermissions().stream()
                        .map(permission -> new SimpleGrantedAuthority(permission.getName()))
                        .collect(Collectors.toSet())
        ));
        SecurityContextHolder.setContext(context);

        try {
            filterChain.doFilter(request, response);
        } finally {
            SecurityContextHolder.clearContext();
        }
    }

    @Override
    protected boolean shouldNotFilter(final HttpServletRequest request) {
        Objects.requireNonNull(request, "request is marked non-null but is null");
        final String uri = request.getRequestURI();
        final String contextPath = request.getContextPath();
        if (uri.startsWith(contextPath + ENDPOINT_PREFIX)) {
            return false;
        }
        return !uri.startsWith("/v1/api" + ENDPOINT_PREFIX);
    }

    private boolean hasRefreshPermission(final UserEntity user) {
        final Set<String> permissions = user.getPermissions().stream()
                .map(RolePermissionEntity::getName)
                .collect(Collectors.toSet());
        return permissions.contains(UserPermission.ROLE_ADMIN_UPDATE.name());
    }

    private BasicCredentials decode(final String authorization) {
        final String encodedCredentials = authorization.substring(BASIC_PREFIX.length());
        final String decodedCredentials = new String(Base64.getDecoder().decode(encodedCredentials), StandardCharsets.UTF_8);
        final int separator = decodedCredentials.indexOf(':');
        if (separator < 0) {
            return new BasicCredentials(decodedCredentials, "");
        }
        return new BasicCredentials(
                decodedCredentials.substring(0, separator),
                decodedCredentials.substring(separator + 1)
        );
    }

    private void unauthorized(final HttpServletResponse response) throws IOException {
        response.setStatus(HttpStatus.UNAUTHORIZED.value());
        response.setHeader(HttpHeaders.WWW_AUTHENTICATE, "Basic realm=\"shipment-read-sync\"");
        response.getWriter().write("Unauthorized");
    }

    private record BasicCredentials(String username, String password) {
    }
}
