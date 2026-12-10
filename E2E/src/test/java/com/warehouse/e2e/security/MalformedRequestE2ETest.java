package com.warehouse.e2e.security;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.net.http.HttpResponse;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

import javax.sql.DataSource;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.web.servlet.mvc.method.annotation.RequestMappingHandlerMapping;

import com.warehouse.e2e.AbstractE2ETest;
import com.warehouse.e2e.base.E2EOperators;
import com.warehouse.e2e.base.E2EUser;
import com.warehouse.e2e.client.ManagerSessionClient;
import com.warehouse.e2e.security.EndpointInventory.Endpoint;

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class MalformedRequestE2ETest extends AbstractE2ETest {

    private static final List<String> MALFORMED_BODIES = List.of("{}", "[]", "\"text\"", "{", "{\"id\":\"x\"}");

    private static final List<String> MALFORMED_IDENTIFIERS = List.of("not-a-number", "99999999999999999999", "-1");

    private final String restUrl;

    private final List<Endpoint> endpoints;

    private ManagerSessionClient admin;

    MalformedRequestE2ETest(@LocalServerPort final int serverPort, final DataSource dataSource,
                            @Qualifier("requestMappingHandlerMapping")
                            final RequestMappingHandlerMapping handlerMapping) {
        super(serverPort, dataSource);
        this.restUrl = "http://localhost:" + serverPort + "/v1/api";
        this.endpoints = EndpointInventory.collect(handlerMapping);
    }

    @BeforeAll
    void seedAndLogin() {
        executeSqlScript(E2EOperators.TWO_OPERATORS_SEED);
        admin = ManagerSessionClient.loggedIn(restUrl, E2EUser.OPERATOR_A_ADMIN);
    }

    @Test
    void shouldNeverAnswerMalformedRequestsWithServerError() throws IOException {
        final List<String> violations = new ArrayList<>();

        endpoints.stream()
                .filter(EndpointScopes::isOrganizationSession)
                .filter(endpoint -> !EndpointScopes.dependsOnServiceOutsideE2E(endpoint))
                .flatMap(this::malformedCalls)
                .forEach(call -> {
                    final HttpResponse<String> response = admin.exchange(call.endpoint().method(), call.path(), call.body());
                    if (response.statusCode() >= 500) {
                        violations.add(response.statusCode() + " " + call.endpoint().method() + " " + call.path() + " body="
                                + call.body() + " (" + call.endpoint().handler() + ") "
                                + abbreviate(response.body()));
                    }
                });

        final Path reportFile = Path.of("target", "malformed-request-violations.txt");
        Files.createDirectories(reportFile.getParent());
        Files.write(reportFile, violations);

        assertThat(violations).as("Server errors for malformed requests (details in %s)", reportFile).isEmpty();
    }

    private Stream<MalformedCall> malformedCalls(final Endpoint endpoint) {
        final Stream<MalformedCall> bodies = endpoint.requiresBody()
                ? MALFORMED_BODIES.stream().map(body -> new MalformedCall(endpoint, endpoint.samplePath(), body))
                : Stream.empty();
        final Stream<MalformedCall> identifiers = endpoint.pattern().contains("{")
                ? MALFORMED_IDENTIFIERS.stream().map(identifier -> new MalformedCall(endpoint,
                endpoint.samplePath().replace(EndpointInventory.SAMPLE_IDENTIFIER, identifier),
                endpoint.requiresBody() ? "{}" : null))
                : Stream.empty();
        return Stream.concat(bodies, identifiers);
    }

    private String abbreviate(final String body) {
        return body == null ? "" : body.substring(0, Math.min(body.length(), 200)).replace('\n', ' ');
    }

    private record MalformedCall(Endpoint endpoint, String path, String body) {
    }
}
