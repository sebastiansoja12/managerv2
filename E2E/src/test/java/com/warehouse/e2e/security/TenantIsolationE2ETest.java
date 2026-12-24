package com.warehouse.e2e.security;

import static com.warehouse.e2e.base.E2ETenants.TENANT_A_SHIPMENT;
import static com.warehouse.e2e.base.E2ETenants.TENANT_B_SHIPMENT;
import static org.assertj.core.api.Assertions.assertThat;

import java.net.http.HttpResponse;
import java.time.LocalDate;

import javax.sql.DataSource;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.springframework.boot.test.web.server.LocalServerPort;

import com.warehouse.commonassets.context.TenantContext;
import com.warehouse.commonassets.identificator.TenantId;
import com.warehouse.e2e.AbstractE2ETest;
import com.warehouse.e2e.base.E2ETenants;
import com.warehouse.e2e.base.E2EUser;
import com.warehouse.e2e.client.ManagerSessionClient;
import com.warehouse.organisationstructure.department.api.DepartmentReadModelRebuildApiService;

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class TenantIsolationE2ETest extends AbstractE2ETest {

    private final String restUrl;

    private final TenantContext tenantContext;

    private final DepartmentReadModelRebuildApiService departmentReadModelRebuildApiService;

    TenantIsolationE2ETest(@LocalServerPort final int serverPort, final DataSource dataSource,
                             final TenantContext tenantContext,
                             final DepartmentReadModelRebuildApiService departmentReadModelRebuildApiService) {
        super(serverPort, dataSource);
        this.restUrl = "http://localhost:" + serverPort + "/v1/api";
        this.tenantContext = tenantContext;
        this.departmentReadModelRebuildApiService = departmentReadModelRebuildApiService;
    }

    @BeforeAll
    void seed() {
        executeSqlScript(E2ETenants.TWO_TENANTS_SEED);
        rebuildDepartmentReadModel(E2ETenants.TENANT_A);
        rebuildDepartmentReadModel(E2ETenants.TENANT_B);
    }

    @Test
    void shouldReturnOwnShipment() {
        final HttpResponse<String> response = ManagerSessionClient.loggedIn(restUrl, E2EUser.TENANT_A_MANAGER)
                .get("/shipments/" + TENANT_A_SHIPMENT.getValue());

        assertThat(response.statusCode()).as(response.body()).isEqualTo(200);
    }

    @Test
    void shouldHideShipmentOfAnotherTenant() {
        final HttpResponse<String> response = ManagerSessionClient.loggedIn(restUrl, E2EUser.TENANT_A_MANAGER)
                .get("/shipments/" + TENANT_B_SHIPMENT.getValue());

        assertThat(response.statusCode()).as(response.body()).isEqualTo(404);
    }

    @Test
    void shouldHideShipmentOfAnotherTenantByTrackingNumber() {
        final HttpResponse<String> response = ManagerSessionClient.loggedIn(restUrl, E2EUser.TENANT_B_MANAGER)
                .get("/shipments/tracking-numbers/E2E-TENANT-A-2301");

        assertThat(response.statusCode()).as(response.body()).isEqualTo(404);
    }

    @Test
    void shouldListOnlyDepartmentsOfOwnTenant() {
        final HttpResponse<String> response = ManagerSessionClient.loggedIn(restUrl, E2EUser.TENANT_A_ADMIN)
                .get("/departments");

        assertThat(response.statusCode()).as(response.body()).isEqualTo(200);
        assertThat(response.body()).contains("E2A").doesNotContain("E2B");
    }

    @Test
    void shouldHideDepartmentOfAnotherTenantByCode() {
        final HttpResponse<String> response = ManagerSessionClient.loggedIn(restUrl, E2EUser.TENANT_A_ADMIN)
                .get("/departments/E2B");

        assertThat(response.statusCode()).as(response.body()).isIn(403, 404);
    }

    @Test
    void shouldHideDepartmentOfAnotherTenantById() {
        final HttpResponse<String> response = ManagerSessionClient.loggedIn(restUrl, E2EUser.TENANT_A_ADMIN)
                .get("/departments/id/2002");

        assertThat(response.statusCode()).as(response.body()).isIn(403, 404);
    }

    @Test
    void shouldListOnlyUsersOfOwnTenant() {
        final HttpResponse<String> response = ManagerSessionClient.loggedIn(restUrl, E2EUser.TENANT_A_ADMIN)
                .get("/users");

        assertThat(response.statusCode()).as(response.body()).isEqualTo(200);
        assertThat(response.body()).contains("e2e.a.").doesNotContain("e2e.b.");
    }

    @Test
    void shouldHideUserOfAnotherTenantByUsername() {
        final HttpResponse<String> response = ManagerSessionClient.loggedIn(restUrl, E2EUser.TENANT_A_ADMIN)
                .get("/users/" + E2EUser.TENANT_B_ADMIN.username());

        assertThat(response.statusCode()).as(response.body()).isIn(403, 404);
    }

    @Test
    void shouldNotConfirmExistenceOfShipmentOfAnotherTenant() {
        final HttpResponse<String> response = ManagerSessionClient.loggedIn(restUrl, E2EUser.TENANT_A_ADMIN)
                .get("/shipments/exists/" + TENANT_B_SHIPMENT.getValue());

        assertThat(response.body()).doesNotContain("true");
    }

    private void rebuildDepartmentReadModel(final TenantId tenantId) {
        tenantContext.runAs(tenantId, () -> departmentReadModelRebuildApiService.rebuildReadModels(
                tenantId.value(), LocalDate.now().minusYears(10), LocalDate.now().plusDays(1)));
    }
}
