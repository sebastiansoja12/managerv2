package com.warehouse.platformadministration.infrastructure.adapter.primary;

import tools.jackson.databind.ObjectMapper;
import com.warehouse.platformadministration.application.port.primary.MaintenanceModePort;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.web.servlet.HandlerInterceptor;

import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;

public class MaintenanceModeInterceptor implements HandlerInterceptor {

    private static final Logger log = LoggerFactory.getLogger(MaintenanceModeInterceptor.class);

    private final MaintenanceModePort maintenanceModePort;

    private final ObjectMapper objectMapper;

    public MaintenanceModeInterceptor(final MaintenanceModePort maintenanceModePort, final ObjectMapper objectMapper) {
        this.maintenanceModePort = maintenanceModePort;
        this.objectMapper = objectMapper;
    }

    @Override
    public boolean preHandle(final HttpServletRequest request,
                             final HttpServletResponse response,
                             final Object handler) throws IOException {
        Objects.requireNonNull(request, "request is marked non-null but is null");
        Objects.requireNonNull(response, "response is marked non-null but is null");
        Objects.requireNonNull(handler, "handler is marked non-null but is null");
        if (HttpMethod.OPTIONS.matches(request.getMethod())) {
            return true;
        }
        final String path = request.getRequestURI().substring(request.getContextPath().length());
        final boolean blocked;
        try {
            blocked = maintenanceModePort.isBlocked(path, request.getMethod());
        } catch (RuntimeException exception) {
            log.error("Could not resolve maintenance mode for {}", path, exception);
            return true;
        }
        if (!blocked) {
            return true;
        }
        final Map<String, Object> body = new LinkedHashMap<>();
        body.put("maintenance", true);
        body.put("message", maintenanceModePort.current().message());
        response.setStatus(HttpServletResponse.SC_SERVICE_UNAVAILABLE);
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setCharacterEncoding("UTF-8");
        response.setHeader("Retry-After", "60");
        objectMapper.writeValue(response.getOutputStream(), body);
        return false;
    }
}
