package com.warehouse.e2e;

import static com.warehouse.e2e.LogisticsE2EFixture.TERMINAL_DEVICE_SEED;
import static com.warehouse.e2e.LogisticsE2EFixture.UNKNOWN_TERMINAL_TRACKING_NUMBER;
import static com.warehouse.e2e.LogisticsE2EFixture.WAREHOUSE_DEVICE_ID;
import static com.warehouse.e2e.LogisticsE2EFixture.WAREHOUSE_TERMINAL_SEED;
import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.Map;

import javax.sql.DataSource;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.springframework.boot.test.web.server.LocalServerPort;

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class TerminalRoleAccessE2ETest extends AbstractE2ETest {

    TerminalRoleAccessE2ETest(@LocalServerPort final int serverPort, final DataSource dataSource) {
        super(serverPort, dataSource);
    }

    @BeforeAll
    void seed() {
        executeSqlScript(TERMINAL_DEVICE_SEED);
        executeSqlScript(WAREHOUSE_TERMINAL_SEED);
    }

    @Test
    void shouldRefuseCourierProcessForWarehouseWorkerEvenWhenDeviceClaimsSupplier() {
        final TerminalSoapClient.SoapResponse response = terminalSoapClient.sendRejectRequest(
                LogisticsE2EFixture.warehouseRejectRequest(UNKNOWN_TERMINAL_TRACKING_NUMBER));

        assertThat(response.statusCode()).as("SOAP response: %s", response.body()).isEqualTo(500);
        assertThat(response.body()).contains("Role WAREHOUSE is not allowed to run REJECT process");

        final List<Map<String, Object>> processLogs = warehouseProcessLogs("RejectRequest");
        assertThat(processLogs).hasSize(1);
        assertThat(processLogs.getFirst().get("status")).isEqualTo("FAILURE");
        assertThat(processLogs.getFirst().get("fault_description"))
                .isEqualTo("Role WAREHOUSE is not allowed to run REJECT process");
    }

    @Test
    void shouldLetWarehouseWorkerRunAcceptProcess() {
        final TerminalSoapClient.SoapResponse response = terminalSoapClient.sendAcceptRequest(
                LogisticsE2EFixture.warehouseAcceptRequest(UNKNOWN_TERMINAL_TRACKING_NUMBER));

        assertThat(response.body()).doesNotContain("is not allowed to run");
        assertThat(warehouseProcessLogs("AcceptRequest")).hasSize(1)
                .allSatisfy(processLog -> assertThat(String.valueOf(processLog.get("fault_description")))
                        .doesNotContain("is not allowed to run"));
    }

    private List<Map<String, Object>> warehouseProcessLogs(final String requestRoot) {
        return jdbcClient.sql("""
                        SELECT status, fault_description
                        FROM process_logs
                        WHERE device_id = :deviceId
                          AND request LIKE :requestRoot
                        """)
                .param("deviceId", WAREHOUSE_DEVICE_ID.value())
                .param("requestRoot", "%" + requestRoot + "%")
                .query()
                .listOfRows();
    }
}
