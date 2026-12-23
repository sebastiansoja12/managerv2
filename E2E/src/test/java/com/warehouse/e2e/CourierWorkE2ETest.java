package com.warehouse.e2e;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;

import java.net.http.HttpResponse;
import java.time.Duration;

import javax.sql.DataSource;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.TestMethodOrder;
import org.springframework.boot.test.web.server.LocalServerPort;

import com.warehouse.e2e.base.E2EOperators;
import com.warehouse.e2e.base.E2EUser;
import com.warehouse.e2e.client.ManagerSessionClient;

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class CourierWorkE2ETest extends AbstractE2ETest {

    private static final String SUMMARY = "/deliveries/courier-work?departmentId=2001";

    private static final String DELIVERIES = "/deliveries/courier-work/deliveries?departmentId=2001";

    private final String restUrl;

    private ManagerSessionClient manager;

    CourierWorkE2ETest(@LocalServerPort final int serverPort, final DataSource dataSource) {
        super(serverPort, dataSource);
        this.restUrl = "http://localhost:" + serverPort + "/v1/api";
    }

    @BeforeAll
    void seed() {
        executeSqlScript(E2EOperators.TWO_OPERATORS_SEED);
        executeSqlScript("sql/courier-work-seed.sql");
        manager = ManagerSessionClient.loggedIn(restUrl, E2EUser.OPERATOR_A_MANAGER);
    }

    @Test
    @Order(1)
    void shouldCountAndListOnlyWorkOfTheOperator() {
        assertThat(body(SUMMARY))
                .contains("{\"supplierId\":null,\"toDo\":1,\"failed\":0,\"completed\":0}")
                .contains("{\"supplierId\":\"940030\",\"toDo\":0,\"failed\":1,\"completed\":0}");
        assertThat(body(DELIVERIES)).contains("e2e-work-waiting").doesNotContain("e2e-work-failed");
        assertThat(body(DELIVERIES + "&supplierId=940030&state=FAILED"))
                .contains("e2e-work-failed", "\"lastStepStatus\":\"UNAVAILABLE\"")
                .doesNotContain("e2e-work-other-operator");
    }

    @Test
    @Order(2)
    void shouldMoveDeliveryToTheAssignedCourier() {
        final HttpResponse<String> assigned = manager.put("/deliveries/e2e-work-waiting/supplier",
                "{\"supplierId\":940031,\"vehicleId\":null}");

        assertThat(assigned.statusCode()).as(assigned.body()).isEqualTo(200);
        await().atMost(Duration.ofSeconds(30)).untilAsserted(() -> assertThat(body(SUMMARY))
                .contains("{\"supplierId\":\"940031\",\"toDo\":1,\"failed\":0,\"completed\":0}")
                .doesNotContain("\"supplierId\":null"));
    }

    @Test
    @Order(3)
    void shouldRejectUnknownWorkState() {
        assertThat(manager.get(DELIVERIES + "&state=UNKNOWN").statusCode()).isEqualTo(400);
    }

    private String body(final String path) {
        final HttpResponse<String> response = manager.get(path);
        assertThat(response.statusCode()).as(response.body()).isEqualTo(200);
        return response.body();
    }
}
