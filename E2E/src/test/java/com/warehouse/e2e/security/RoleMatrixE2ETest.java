package com.warehouse.e2e.security;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.net.http.HttpResponse;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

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
class RoleMatrixE2ETest extends AbstractE2ETest {

    private static final List<E2EUser> USERS = List.of(E2EUser.OPERATOR_B_USER, E2EUser.OPERATOR_B_SUPPLIER,
            E2EUser.OPERATOR_B_MANAGER, E2EUser.OPERATOR_B_ADMIN);

    private static final Set<Integer> REJECTED_BEFORE_HANDLER = Set.of(400, 415);

    private static final List<String> ACCESS_RULE_DENIALS = List.of(
            "User does not have required permissions",
            "User does not have required account level",
            "Platform owner is required",
            "Organization user is required",
            "Business customer cannot access organization endpoints",
            "User department is missing",
            "User department is inactive or deleted",
            "User is inactive or deleted");

    private final String restUrl;

    private final List<Endpoint> endpoints;

    private final Map<E2EUser, ManagerSessionClient> sessions = new EnumMap<>(E2EUser.class);

    RoleMatrixE2ETest(@LocalServerPort final int serverPort, final DataSource dataSource,
                      @Qualifier("requestMappingHandlerMapping") final RequestMappingHandlerMapping handlerMapping) {
        super(serverPort, dataSource);
        this.restUrl = "http://localhost:" + serverPort + "/v1/api";
        this.endpoints = EndpointInventory.collect(handlerMapping);
    }

    @BeforeAll
    void seedAndLogin() {
        executeSqlScript(E2EOperators.TWO_OPERATORS_SEED);
        USERS.forEach(user -> sessions.put(user, ManagerSessionClient.loggedIn(restUrl, user)));
    }

    @Test
    void shouldEnforceAccessRulesDeclaredOnEveryGuardedEndpoint() throws IOException {
        final List<String> report = new ArrayList<>(List.of("method;pattern;handler;user;expected;status;body"));
        final List<String> violations = new ArrayList<>();

        endpoints.stream()
                .filter(EndpointScopes::isOrganizationSession)
                .filter(endpoint -> endpoint.accessRule() != null)
                .forEach(endpoint -> USERS.forEach(user -> {
                    final boolean allowed = AccessRules.allows(endpoint.accessRule(), user);
                    final HttpResponse<String> response = sessions.get(user).exchange(endpoint.method(),
                            endpoint.samplePath(), endpoint.requiresBody() ? "{}" : null);
                    final int status = response.statusCode();
                    report.add(endpoint.method() + ";" + endpoint.pattern() + ";" + endpoint.handler() + ";" + user
                            + ";" + (allowed ? "ALLOW" : "DENY") + ";" + status + ";"
                            + abbreviate(response.body()).replace(';', ','));
                    if (allowed && (status == 401 || deniedByAccessRule(status, response.body()))) {
                        violations.add("ALLOW expected, got " + status + " for " + user + ": " + endpoint + " "
                                + abbreviate(response.body()));
                    }
                    if (!allowed && status != 403 && !REJECTED_BEFORE_HANDLER.contains(status)) {
                        violations.add("DENY expected, got " + status + " for " + user + ": " + endpoint + " "
                                + abbreviate(response.body()));
                    }
                }));

        final Path reportFile = Path.of("target", "role-matrix.csv");
        Files.createDirectories(reportFile.getParent());
        Files.write(reportFile, report);

        assertThat(violations).as("Role matrix violations (details in target/role-matrix.csv)").isEmpty();
    }

    @Test
    void shouldRejectOrganizationUsersOnPlatformOwnerEndpoints() {
        final ManagerSessionClient admin = sessions.get(E2EUser.OPERATOR_B_ADMIN);

        final List<String> violations = endpoints.stream()
                .filter(EndpointScopes::isPlatformOwnerOnly)
                .map(endpoint -> {
                    final HttpResponse<String> response = admin.exchange(endpoint.method(), endpoint.samplePath(),
                            endpoint.requiresBody() ? "{}" : null);
                    return response.statusCode() == 401 || response.statusCode() == 403
                            ? null
                            : response.statusCode() + " " + endpoint;
                })
                .filter(violation -> violation != null)
                .toList();

        assertThat(violations).as("Platform owner endpoints reachable by an organization admin").isEmpty();
    }

    @Test
    void shouldGuardEveryOrganizationEndpointWithAccessRule() throws IOException {
        final List<String> unguarded = endpoints.stream()
                .filter(EndpointScopes::isOrganizationSession)
                .filter(endpoint -> endpoint.accessRule() == null)
                .filter(endpoint -> !EndpointScopes.isAllowedWithoutAccessRule(endpoint))
                .map(Endpoint::toString)
                .toList();

        final Path reportFile = Path.of("target", "endpoints-without-access-rule.txt");
        Files.createDirectories(reportFile.getParent());
        Files.write(reportFile, unguarded);

        assertThat(unguarded).as("Organization endpoints without @AccessUserControl").isEmpty();
    }

    private boolean deniedByAccessRule(final int status, final String body) {
        return status == 403 && body != null && ACCESS_RULE_DENIALS.stream().anyMatch(body::contains);
    }

    private String abbreviate(final String body) {
        return body == null ? "" : body.substring(0, Math.min(body.length(), 160)).replace('\n', ' ');
    }
}
