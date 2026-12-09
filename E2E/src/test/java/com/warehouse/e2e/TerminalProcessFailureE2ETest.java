package com.warehouse.e2e;

import static com.warehouse.e2e.LogisticsE2EFixture.TERMINAL_DEVICE_ID;
import static com.warehouse.e2e.LogisticsE2EFixture.TERMINAL_DEVICE_SEED;
import static com.warehouse.e2e.LogisticsE2EFixture.UNKNOWN_TERMINAL_TRACKING_NUMBER;
import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.Map;

import javax.sql.DataSource;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.springframework.boot.test.web.server.LocalServerPort;

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class TerminalProcessFailureE2ETest extends AbstractE2ETest {

    TerminalProcessFailureE2ETest(@LocalServerPort final int serverPort, final DataSource dataSource) {
        super(serverPort, dataSource);
    }

    @BeforeAll
    void seed() {
        executeSqlScript(TERMINAL_DEVICE_SEED);
    }

    @Test
    void shouldFailRejectOfUnknownShipmentWithSoapFaultAndFailedProcess() {
        final TerminalSoapClient.SoapResponse response = terminalSoapClient.sendRejectRequest(
                LogisticsE2EFixture.deliveryRejectRequest(UNKNOWN_TERMINAL_TRACKING_NUMBER));

        assertSoapFault(response);
        assertFailedProcessFor(UNKNOWN_TERMINAL_TRACKING_NUMBER.value(), "RejectRequest");
    }

    @Test
    void shouldFailMissedReportOfUnknownShipmentWithSoapFaultAndFailedProcess() {
        final TerminalSoapClient.SoapResponse response = terminalSoapClient.sendMissedRequest(
                LogisticsE2EFixture.deliveryMissedRequest(UNKNOWN_TERMINAL_TRACKING_NUMBER));

        assertSoapFault(response);
        assertFailedProcessFor(UNKNOWN_TERMINAL_TRACKING_NUMBER.value(), "MissedRequest");
    }

    private static void assertSoapFault(final TerminalSoapClient.SoapResponse response) {
        assertThat(response.statusCode()).as("SOAP response: %s", response.body()).isEqualTo(500);
        assertThat(response.count("Fault")).isEqualTo(1);
    }

    private void assertFailedProcessFor(final String trackingNumber, final String requestRoot) {
        final List<Map<String, Object>> processLogs = jdbcClient.sql("""
                        SELECT status, fault_description, device_id
                        FROM process_logs
                        WHERE request LIKE :trackingNumber
                          AND request LIKE :requestRoot
                        """)
                .param("trackingNumber", "%" + trackingNumber + "%")
                .param("requestRoot", "%" + requestRoot + "%")
                .query()
                .listOfRows();

        assertThat(processLogs).hasSize(1);
        assertThat(processLogs.getFirst().get("status")).isEqualTo("FAILURE");
        assertThat((String) processLogs.getFirst().get("fault_description")).contains(trackingNumber);
        assertThat(processLogs.getFirst().get("device_id")).isEqualTo(TERMINAL_DEVICE_ID.value());
    }
}
