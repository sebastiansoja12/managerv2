package com.warehouse.auth.configuration;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.authentication.InsufficientAuthenticationException;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

class UserAuthenticationEntryPointTest {

    private final UserAuthenticationEntryPoint entryPoint = new UserAuthenticationEntryPoint();

    @Test
    void shouldReturnProblemDetailsWithoutExceptionInternals() throws Exception {
        final MockHttpServletRequest request = new MockHttpServletRequest("GET", "/v1/api/auth/me");
        request.setRequestURI("/v1/api/auth/me");
        final MockHttpServletResponse response = new MockHttpServletResponse();

        entryPoint.commence(request, response, new InsufficientAuthenticationException("Full authentication required"));

        final JsonNode body = JsonMapper.builder().build().readTree(response.getContentAsString());
        assertThat(response.getStatus()).isEqualTo(401);
        assertThat(response.getContentType()).isEqualTo(MediaType.APPLICATION_PROBLEM_JSON_VALUE);
        assertThat(body.get("status").asInt()).isEqualTo(401);
        assertThat(body.get("title").asString()).isEqualTo("Unauthorized");
        assertThat(body.get("instance").asString()).isEqualTo("/v1/api/auth/me");
        assertThat(body.has("stackTrace")).isFalse();
        assertThat(body.has("cause")).isFalse();
    }
}
