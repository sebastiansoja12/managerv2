package com.warehouse.e2e.security;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.net.http.HttpResponse;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.stream.Collectors;

import javax.sql.DataSource;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.util.AntPathMatcher;
import org.springframework.web.servlet.mvc.method.annotation.RequestMappingHandlerMapping;

import com.warehouse.e2e.AbstractE2ETest;
import com.warehouse.e2e.base.E2EOperators;
import com.warehouse.e2e.base.E2EUser;
import com.warehouse.e2e.client.ManagerSessionClient;
import com.warehouse.e2e.security.EndpointInventory.Endpoint;

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class EndpointSecurityE2ETest extends AbstractE2ETest {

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

    private static final List<Integer> REJECTED_STATUSES = List.of(401, 403);

    private final String restUrl;

    private final List<Endpoint> endpoints;

    EndpointSecurityE2ETest(@LocalServerPort final int serverPort, final DataSource dataSource,
                            @Qualifier("requestMappingHandlerMapping") final RequestMappingHandlerMapping handlerMapping) {
        super(serverPort, dataSource);
        this.restUrl = "http://localhost:" + serverPort + "/v1/api";
        this.endpoints = EndpointInventory.collect(handlerMapping);
    }

    @BeforeAll
    void seedAndWriteInventory() throws IOException {
        executeSqlScript(E2EOperators.TWO_OPERATORS_SEED);
        final Path report = Path.of("target", "endpoint-inventory.csv");
        Files.createDirectories(report.getParent());
        Files.writeString(report, "method;pattern;handler;public\n" + endpoints.stream()
                .map(endpoint -> endpoint.method() + ";" + endpoint.pattern() + ";" + endpoint.handler() + ";"
                        + isPublic(endpoint))
                .collect(Collectors.joining("\n")));
    }

    @Test
    void shouldDiscoverApplicationEndpoints() {
        assertThat(endpoints.size()).isGreaterThan(300);
    }

    @Test
    void shouldRejectAnonymousCallsToEveryProtectedEndpoint() {
        final ManagerSessionClient anonymous = ManagerSessionClient.anonymous(restUrl);

        final List<String> violations = endpoints.stream()
                .filter(endpoint -> !isPublic(endpoint))
                .map(endpoint -> {
                    final HttpResponse<String> response = anonymous.exchange(endpoint.method(),
                            endpoint.samplePath(), endpoint.requiresBody() ? "{}" : null);
                    return response.statusCode() == 401 ? null : response.statusCode() + " " + endpoint;
                })
                .filter(violation -> violation != null)
                .toList();

        assertThat(violations)
                .as("Endpoints reachable without authentication (expected 401)")
                .isEmpty();
    }

    @Test
    void shouldRejectStateChangingCallsWithoutCsrfToken() {
        final ManagerSessionClient admin = ManagerSessionClient.loggedIn(restUrl, E2EUser.OPERATOR_A_ADMIN);

        final List<String> violations = endpoints.stream()
                .filter(endpoint -> !isPublic(endpoint))
                .filter(endpoint -> !List.of("GET", "HEAD", "OPTIONS").contains(endpoint.method()))
                .map(endpoint -> {
                    final HttpResponse<String> response = admin.exchangeWithoutCsrf(endpoint.method(),
                            endpoint.samplePath(), endpoint.requiresBody() ? "{}" : null);
                    return REJECTED_STATUSES.contains(response.statusCode())
                            ? null
                            : response.statusCode() + " " + endpoint;
                })
                .filter(violation -> violation != null)
                .toList();

        assertThat(violations)
                .as("State-changing endpoints accepted without CSRF token (expected 401/403)")
                .isEmpty();
    }

    private boolean isPublic(final Endpoint endpoint) {
        return PUBLIC_ENDPOINTS.contains(endpoint.method() + " " + endpoint.pattern())
                || PUBLIC_PATTERNS.stream().anyMatch(pattern -> PATH_MATCHER.match(pattern, endpoint.samplePath()));
    }
}
