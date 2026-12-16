package com.warehouse.auth.infrastructure.adapter.secondary.filter;

import com.warehouse.auth.configuration.ApiExposureProperties;
import com.warehouse.auth.configuration.AuthCookieService;
import com.warehouse.auth.domain.model.OrganizationUser;
import com.warehouse.auth.application.port.primary.PlatformOwnerAuthenticationPort;
import com.warehouse.auth.application.service.DepartmentService;
import com.warehouse.auth.application.service.JwtService;
import com.warehouse.auth.application.service.OperatorAccessPolicy;
import com.warehouse.auth.domain.vo.Impersonation;
import com.warehouse.auth.infrastructure.adapter.primary.ActingDepartmentHeader;
import com.warehouse.auth.infrastructure.adapter.secondary.exception.UserNotFoundException;
import com.warehouse.commonassets.identificator.DepartmentId;
import io.jsonwebtoken.JwtException;
import com.warehouse.commonassets.model.UsernameTenantPasswordAuthenticationToken;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import com.warehouse.auth.infrastructure.adapter.secondary.mapper.GrantedAuthorityMapper;
import com.warehouse.auth.application.port.primary.UserPort;

@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private static final Logger log = LoggerFactory.getLogger(JwtAuthenticationFilter.class);

    public static final String IMPERSONATION_ATTRIBUTE = JwtAuthenticationFilter.class.getName() + ".impersonation";

    public static final String USERNAME_ATTRIBUTE = JwtAuthenticationFilter.class.getName() + ".username";

    private static final List<String> DEVICE_ENDPOINTS = List.of(
            "/v1/api/ws"
    );

    private final JwtService jwtService;

    private final UserPort userPort;

    private final AuthCookieService authCookieService;

    private final PlatformOwnerAuthenticationPort platformOwnerAuthenticationPort;

    private final OperatorAccessPolicy operatorAccessPolicy;

    private final ApiExposureProperties apiExposureProperties;

    private final DepartmentService departmentService;

    private final ActingDepartmentHeader actingDepartmentHeader = new ActingDepartmentHeader();

    public JwtAuthenticationFilter(final JwtService jwtService,
                                   final UserPort userPort,
                                   final AuthCookieService authCookieService,
                                   final PlatformOwnerAuthenticationPort platformOwnerAuthenticationPort,
                                   final OperatorAccessPolicy operatorAccessPolicy,
                                   final ApiExposureProperties apiExposureProperties,
                                   final DepartmentService departmentService) {
        this.jwtService = jwtService;
        this.userPort = userPort;
        this.authCookieService = authCookieService;
        this.platformOwnerAuthenticationPort = platformOwnerAuthenticationPort;
        this.operatorAccessPolicy = operatorAccessPolicy;
        this.apiExposureProperties = apiExposureProperties;
        this.departmentService = departmentService;
    }

	@Override
	protected void doFilterInternal(final HttpServletRequest request,
                                    final HttpServletResponse response,
                                    final FilterChain filterChain) throws ServletException, IOException {
		Objects.requireNonNull(request, "request is marked non-null but is null");
		Objects.requireNonNull(response, "response is marked non-null but is null");
		Objects.requireNonNull(filterChain, "filterChain is marked non-null but is null");
		final String jwt = authCookieService.readAccessToken(request).orElse(null);
		if (jwt == null) {
			filterChain.doFilter(request, response);
			return;
		}

		try {
            final String username = jwtService.extractUsername(jwt);
            if (username != null && SecurityContextHolder.getContext().getAuthentication() == null) {
                final OrganizationUser user = this.userPort.findUser(username);

                final Optional<Impersonation> impersonation = jwtService.extractImpersonation(jwt);
                final boolean impersonationActive = impersonation
                        .map(value -> platformOwnerAuthenticationPort.isImpersonationActive(value, user.operatorId()))
                        .orElse(true);

                if (impersonationActive
                        && !user.isBusinessCustomer()
                        && jwtService.isTokenValid(jwt, user)
                        && operatorAccessPolicy.allowsAccess(user.operatorId(),
                        jwtService.extractIssuedAt(jwt).orElse(null), impersonation.isPresent())) {
                    impersonation.ifPresent(value -> request.setAttribute(IMPERSONATION_ATTRIBUTE, value));
                    request.setAttribute(USERNAME_ATTRIBUTE, username);
                    final SecurityContext context = SecurityContextHolder.createEmptyContext();
                    final UsernameTenantPasswordAuthenticationToken authToken = new UsernameTenantPasswordAuthenticationToken(
                            user.getUserId(), user.operatorId(), this.jwtService.extractDepartmentId(jwt).orElse(null),
                            jwt, GrantedAuthorityMapper.map(user));
                    authToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                    context.setAuthentication(authToken);
                    SecurityContextHolder.setContext(context);
                    departmentService.findActingDepartmentId(user,
                                    actingDepartmentHeader.fromValue(request.getHeader(ActingDepartmentHeader.NAME)))
                            .ifPresent(departmentId -> context.setAuthentication(
                                    actingDepartmentToken(authToken, user, departmentId, jwt)));
                }
            }
        } catch (JwtException | IllegalArgumentException | UserNotFoundException exception) {
            SecurityContextHolder.clearContext();
        } catch (RuntimeException exception) {
            SecurityContextHolder.clearContext();
            log.warn("Access token verification failed", exception);
            response.setStatus(HttpServletResponse.SC_SERVICE_UNAVAILABLE);
            return;
        }
		filterChain.doFilter(request, response);
	}

    private UsernameTenantPasswordAuthenticationToken actingDepartmentToken(
            final UsernameTenantPasswordAuthenticationToken authToken,
            final OrganizationUser user,
            final DepartmentId departmentId,
            final String jwt) {
        final UsernameTenantPasswordAuthenticationToken actingToken = new UsernameTenantPasswordAuthenticationToken(
                user.getUserId(), user.operatorId(), departmentId, jwt, GrantedAuthorityMapper.map(user));
        actingToken.setDetails(authToken.getDetails());
        return actingToken;
    }

    @Override
    protected boolean shouldNotFilter(final HttpServletRequest request) {
        Objects.requireNonNull(request, "request is marked non-null but is null");
        final String uri = request.getRequestURI();
        return DEVICE_ENDPOINTS.stream().anyMatch(uri::startsWith) || apiExposureProperties.isMcpPath(request)
                || apiExposureProperties.isExternalPath(request)
                || PlatformOwnerPaths.matches(request);
    }
}
