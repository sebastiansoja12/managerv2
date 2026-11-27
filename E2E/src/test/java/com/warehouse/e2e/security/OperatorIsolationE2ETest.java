package com.warehouse.e2e.security;

import static com.warehouse.e2e.base.E2EOperators.OPERATOR_A_SHIPMENT;
import static com.warehouse.e2e.base.E2EOperators.OPERATOR_B_SHIPMENT;
import static org.assertj.core.api.Assertions.assertThat;

import java.net.http.HttpResponse;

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
class OperatorIsolationE2ETest extends AbstractE2ETest {

    private final String restUrl;

    OperatorIsolationE2ETest(@LocalServerPort final int serverPort, final DataSource dataSource) {
        super(serverPort, dataSource);
        this.restUrl = "http://localhost:" + serverPort + "/v1/api";
    }

    @BeforeAll
    void seed() {
        executeSqlScript(E2EOperators.TWO_OPERATORS_SEED);
    }

    @Test
    void shouldReturnOwnShipment() {
        final HttpResponse<String> response = ManagerSessionClient.loggedIn(restUrl, E2EUser.OPERATOR_A_MANAGER)
                .get("/shipments/" + OPERATOR_A_SHIPMENT.getValue());

        assertThat(response.statusCode()).as(response.body()).isEqualTo(200);
    }

    @Test
    void shouldHideShipmentOfAnotherOperator() {
        final HttpResponse<String> response = ManagerSessionClient.loggedIn(restUrl, E2EUser.OPERATOR_A_MANAGER)
                .get("/shipments/" + OPERATOR_B_SHIPMENT.getValue());

        assertThat(response.statusCode()).as(response.body()).isEqualTo(404);
    }

    @Test
    void shouldHideShipmentOfAnotherOperatorByTrackingNumber() {
        final HttpResponse<String> response = ManagerSessionClient.loggedIn(restUrl, E2EUser.OPERATOR_B_MANAGER)
                .get("/shipments/tracking-numbers/E2E-OPERATOR-A-2301");

        assertThat(response.statusCode()).as(response.body()).isEqualTo(404);
    }
}
