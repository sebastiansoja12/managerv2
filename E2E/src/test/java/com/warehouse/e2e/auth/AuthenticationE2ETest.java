package com.warehouse.e2e.auth;

import static org.assertj.core.api.Assertions.assertThat;

import java.net.http.HttpResponse;
import java.util.stream.IntStream;

import javax.sql.DataSource;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.springframework.boot.test.web.server.LocalServerPort;

import com.warehouse.e2e.AbstractE2ETest;
import com.warehouse.e2e.base.E2EOperators;
import com.warehouse.e2e.base.E2EUser;
import com.warehouse.e2e.client.ManagerSessionClient;

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class AuthenticationE2ETest extends AbstractE2ETest {

    private static final String LOGIN = "/auth/login";

    private final String restUrl;

    AuthenticationE2ETest(@LocalServerPort final int serverPort, final DataSource dataSource) {
        super(serverPort, dataSource);
        this.restUrl = "http://localhost:" + serverPort + "/v1/api";
    }

    @BeforeAll
    void seed() {
        executeSqlScript(E2EOperators.TWO_OPERATORS_SEED);
    }

    @Test
    void shouldReturnCurrentUserAfterLogin() {
        final ManagerSessionClient session = ManagerSessionClient.loggedIn(restUrl, E2EUser.OPERATOR_A_MANAGER);

        final HttpResponse<String> response = session.get("/auth/me");

        assertThat(response.statusCode()).as(response.body()).isEqualTo(200);
        assertThat(response.body()).contains(E2EUser.OPERATOR_A_MANAGER.username());
    }

    @Test
    void shouldRejectWrongPassword() {
        final HttpResponse<String> response = ManagerSessionClient.anonymous(restUrl).post(LOGIN,
                credentials(E2EUser.OPERATOR_A_USER.username(), "wrong-password"));

        assertThat(response.statusCode()).isEqualTo(401);
    }

    @Test
    void shouldKeepSessionAfterRefresh() {
        final ManagerSessionClient session = ManagerSessionClient.loggedIn(restUrl, E2EUser.OPERATOR_B_MANAGER);

        final HttpResponse<String> refresh = session.post("/auth/refresh", "{}");

        assertThat(refresh.statusCode()).as(refresh.body()).isIn(200, 204);
        assertThat(session.get("/auth/me").statusCode()).isEqualTo(200);
    }

    @Test
    void shouldEndSessionOnLogout() {
        final ManagerSessionClient session = ManagerSessionClient.loggedIn(restUrl, E2EUser.OPERATOR_B_USER);

        final HttpResponse<String> logout = session.post("/auth/logout", "{}");

        assertThat(logout.statusCode()).as(logout.body()).isIn(200, 204);
        assertThat(session.get("/auth/me").statusCode()).isEqualTo(401);
        assertThat(session.post("/auth/refresh", "{}").statusCode()).isIn(401, 403);
    }

    @Test
    void shouldLockAccountAfterTooManyFailedLogins() {
        final ManagerSessionClient anonymous = ManagerSessionClient.anonymous(restUrl);
        final String username = "e2e.lockout@manager.local";

        IntStream.range(0, 10).forEach(attempt ->
                assertThat(anonymous.post(LOGIN, credentials(username, "wrong-" + attempt)).statusCode()).isEqualTo(401));

        assertThat(anonymous.post(LOGIN, credentials(username, "wrong-final")).statusCode()).isEqualTo(429);
    }

    @Test
    void shouldLetPlatformOwnerLogInOnlyThroughPlatformEndpoint() {
        final HttpResponse<String> organizationLogin = ManagerSessionClient.anonymous(restUrl).post(LOGIN,
                credentials(E2EOperators.PLATFORM_OWNER_USERNAME, E2EUser.PASSWORD));
        final ManagerSessionClient platformOwner = ManagerSessionClient.anonymous(restUrl)
                .loginPlatformOwner(E2EOperators.PLATFORM_OWNER_USERNAME, E2EUser.PASSWORD);

        assertThat(organizationLogin.statusCode()).isEqualTo(401);
        assertThat(platformOwner.get("/platform/auth/me").statusCode()).isEqualTo(200);
        assertThat(platformOwner.get("/auth/me").statusCode()).isIn(401, 403);
    }

    private String credentials(final String username, final String password) {
        return "{\"username\":\"" + username + "\",\"password\":\"" + password + "\"}";
    }
}
