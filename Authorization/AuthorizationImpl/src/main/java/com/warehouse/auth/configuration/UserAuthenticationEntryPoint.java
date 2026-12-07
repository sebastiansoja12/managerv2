package com.warehouse.auth.configuration;

import tools.jackson.databind.json.JsonMapper;
import com.warehouse.commonassets.exception.ProblemDetails;
import com.warehouse.commonassets.exception.ProblemCode;
import com.warehouse.commonassets.exception.ProblemDetailsException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.stereotype.Component;

import java.io.IOException;

@Component
public class UserAuthenticationEntryPoint implements AuthenticationEntryPoint {

    private static final JsonMapper OBJECT_MAPPER = JsonMapper.builder().configureForJackson2().build();

	@Override
    public void commence(HttpServletRequest request, HttpServletResponse response,
                         AuthenticationException authException) throws IOException {
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        response.setHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_PROBLEM_JSON_VALUE);
		OBJECT_MAPPER.writeValue(response.getOutputStream(), ProblemDetails.fromException(
                new ProblemDetailsException(ProblemCode.UNAUTHORIZED, HttpServletResponse.SC_UNAUTHORIZED,
                        "Authentication required"), request.getRequestURI(), "Unauthorized"));
    }
}
