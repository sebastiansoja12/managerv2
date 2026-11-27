package com.warehouse.e2e.security;

import static com.warehouse.e2e.base.E2EOperators.OPERATOR_A_SHIPMENT;
import static com.warehouse.e2e.base.E2EOperators.OPERATOR_B_SHIPMENT;
import static org.assertj.core.api.Assertions.assertThat;

import java.net.http.HttpResponse;
import java.time.LocalDate;

import javax.sql.DataSource;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.springframework.boot.test.web.server.LocalServerPort;

import com.warehouse.commonassets.context.OperatorContext;
import com.warehouse.commonassets.identificator.OperatorId;
import com.warehouse.e2e.AbstractE2ETest;
import com.warehouse.e2e.base.E2EOperators;
import com.warehouse.e2e.base.E2EUser;
import com.warehouse.e2e.client.ManagerSessionClient;
import com.warehouse.organisationstructure.department.api.DepartmentReadModelRebuildApiService;

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class OperatorIsolationE2ETest extends AbstractE2ETest {

    private final String restUrl;

    private final OperatorContext operatorContext;

    private final DepartmentReadModelRebuildApiService departmentReadModelRebuildApiService;

    OperatorIsolationE2ETest(@LocalServerPort final int serverPort, final DataSource dataSource,
                             final OperatorContext operatorContext,
                             final DepartmentReadModelRebuildApiService departmentReadModelRebuildApiService) {
        super(serverPort, dataSource);
        this.restUrl = "http://localhost:" + serverPort + "/v1/api";
        this.operatorContext = operatorContext;
        this.departmentReadModelRebuildApiService = departmentReadModelRebuildApiService;
    }

    @BeforeAll
    void seed() {
        executeSqlScript(E2EOperators.TWO_OPERATORS_SEED);
        rebuildDepartmentReadModel(E2EOperators.OPERATOR_A);
        rebuildDepartmentReadModel(E2EOperators.OPERATOR_B);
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

    @Test
    void shouldListOnlyDepartmentsOfOwnOperator() {
        final HttpResponse<String> response = ManagerSessionClient.loggedIn(restUrl, E2EUser.OPERATOR_A_ADMIN)
                .get("/departments");

        assertThat(response.statusCode()).as(response.body()).isEqualTo(200);
        assertThat(response.body()).contains("E2A").doesNotContain("E2B");
    }

    @Test
    void shouldHideDepartmentOfAnotherOperatorByCode() {
        final HttpResponse<String> response = ManagerSessionClient.loggedIn(restUrl, E2EUser.OPERATOR_A_ADMIN)
                .get("/departments/E2B");

        assertThat(response.statusCode()).as(response.body()).isIn(403, 404);
    }

    @Test
    void shouldHideDepartmentOfAnotherOperatorById() {
        final HttpResponse<String> response = ManagerSessionClient.loggedIn(restUrl, E2EUser.OPERATOR_A_ADMIN)
                .get("/departments/id/2002");

        assertThat(response.statusCode()).as(response.body()).isIn(403, 404);
    }

    @Test
    void shouldListOnlyUsersOfOwnOperator() {
        final HttpResponse<String> response = ManagerSessionClient.loggedIn(restUrl, E2EUser.OPERATOR_A_ADMIN)
                .get("/users");

        assertThat(response.statusCode()).as(response.body()).isEqualTo(200);
        assertThat(response.body()).contains("e2e.a.").doesNotContain("e2e.b.");
    }

    @Test
    void shouldHideUserOfAnotherOperatorByUsername() {
        final HttpResponse<String> response = ManagerSessionClient.loggedIn(restUrl, E2EUser.OPERATOR_A_ADMIN)
                .get("/users/" + E2EUser.OPERATOR_B_ADMIN.username());

        assertThat(response.statusCode()).as(response.body()).isIn(403, 404);
    }

    @Test
    void shouldNotConfirmExistenceOfShipmentOfAnotherOperator() {
        final HttpResponse<String> response = ManagerSessionClient.loggedIn(restUrl, E2EUser.OPERATOR_A_ADMIN)
                .get("/shipments/exists/" + OPERATOR_B_SHIPMENT.getValue());

        assertThat(response.body()).doesNotContain("true");
    }

    private void rebuildDepartmentReadModel(final OperatorId operatorId) {
        operatorContext.runAs(operatorId, () -> departmentReadModelRebuildApiService.rebuildReadModels(
                operatorId.value(), LocalDate.now().minusYears(10), LocalDate.now().plusDays(1)));
    }
}
