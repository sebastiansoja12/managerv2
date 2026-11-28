package com.warehouse.auth.configuration;

import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Collections;

import org.slf4j.MDC;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import com.warehouse.commonassets.identificator.OperatorId;
import com.warehouse.commonassets.identificator.UserId;
import com.warehouse.commonassets.model.UsernameTenantPasswordAuthenticationToken;
import com.warehouse.terminal.DeviceApiService;
import com.warehouse.terminal.response.DeviceAuthenticationResponseDto;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Component
@ConditionalOnBean(DeviceApiService.class)
public class DeviceTenantMdcFilter extends OncePerRequestFilter {

    private static final Logger log = LoggerFactory.getLogger(DeviceTenantMdcFilter.class);

    private static final String HEADER_DEVICE_PAIR_KEY = "X-DEVICE-PAIR-KEY";
    private static final String PARAMETER_PAIR_KEY = "pairKey";

    private final DeviceApiService deviceApiService;

    private final ApiExposureProperties apiExposureProperties;

    public DeviceTenantMdcFilter(final DeviceApiService deviceApiService,
                                 final ApiExposureProperties apiExposureProperties) {
        this.deviceApiService = deviceApiService;
        this.apiExposureProperties = apiExposureProperties;
    }

    @Override
    protected void doFilterInternal(final HttpServletRequest request,
                                    final HttpServletResponse response,
                                    final FilterChain filterChain) throws ServletException, IOException {

        initMdc(request);

        final String pairKey = resolvePairKey(request);
        if (pairKey == null || pairKey.isBlank()) {
            unauthorized(response, "Missing device pair key");
            return;
        }

        final DeviceAuthenticationResponseDto authentication;
        try {
            authentication = this.deviceApiService.authenticateByPairKey(pairKey);
        } catch (final RuntimeException ex) {
            internalError(response, "Device authentication service failure");
            return;
        }

        if (authentication == null || !Boolean.TRUE.equals(authentication.value())) {
            unauthorized(response, "Invalid device credentials");
            return;
        }

        final String department = authentication.departmentCode() != null
                ? authentication.departmentCode().value()
                : null;
        if (department == null || department.isBlank()) {
            unauthorized(response, "Missing device department in authenticated context");
            return;
        }

        final Long userId = authentication.userId() != null ? authentication.userId().value() : null;
        final String deviceId = authentication.deviceId() != null ? authentication.deviceId().value() : null;
        final String username = authentication.username() != null ? authentication.username().value() : null;
        final OperatorId operatorId = authentication.operatorId();

        setMdcFromDevice(userId, deviceId, username, operatorId);
        setDeviceAuthentication(resolvePrincipal(userId, deviceId, operatorId), operatorId, pairKey);
        log.info("Incoming {} request (device-auth)", request.getMethod());

        try {
            filterChain.doFilter(request, response);
        } finally {
            MDC.clear();
            SecurityContextHolder.clearContext();
        }
    }

    @Override
    protected boolean shouldNotFilter(final HttpServletRequest request) {
        final String uri = request.getRequestURI();
        if (uri.endsWith(".wsdl") || uri.endsWith(".xsd")) {
            return true;
        }
        return !apiExposureProperties.isPairKeyController(request);
    }

    private String resolvePairKey(final HttpServletRequest request) {
        final String headerPairKey = request.getHeader(HEADER_DEVICE_PAIR_KEY);
        if (headerPairKey != null && !headerPairKey.isBlank()) {
            return headerPairKey;
        }
        return request.getParameter(PARAMETER_PAIR_KEY);
    }

    private void initMdc(final HttpServletRequest request) {
        MDC.put("operator", "N/A");
        MDC.put("user", "N/A");
        MDC.put("username", "N/A");
        MDC.put("uri", request.getRequestURL().toString());
        MDC.put("time", LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME));
        MDC.put("method", request.getMethod());
    }

    private void setMdcFromDevice(final Long userId, final String deviceId, final String username, final OperatorId operatorId) {
        MDC.put("operator", operatorId.toString());
        if (userId != null) {
            MDC.put("user", userId.toString());
        } else if (deviceId != null) {
            MDC.put("user", deviceId);
        }
        if (username != null && !username.isBlank()) {
            MDC.put("username", username);
        }
    }

    private Object resolvePrincipal(final Long userId, final String deviceId, final OperatorId operatorId) {
        if (userId != null) {
            return new UserId(userId);
        }
        if (deviceId != null) {
            return "device:" + deviceId;
        }
        return "device:unknown";
    }

    private void setDeviceAuthentication(final Object principal, final OperatorId operatorId, final String pairKey) {
        final SecurityContext context = SecurityContextHolder.createEmptyContext();
        final UsernameTenantPasswordAuthenticationToken authToken =
                new UsernameTenantPasswordAuthenticationToken(
                        principal,
                        operatorId,
                        pairKey,
                        Collections.emptyList());
        context.setAuthentication(authToken);
        SecurityContextHolder.setContext(context);
    }

    private void unauthorized(final HttpServletResponse response, final String message) throws IOException {
        log.warn("Device authentication failed: {}", message);
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        response.getWriter().write(message);
    }

    private void internalError(final HttpServletResponse response, final String message) throws IOException {
        log.error(message);
        response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
        response.getWriter().write("Internal server error");
    }
}
