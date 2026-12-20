package com.warehouse.e2e;

import static com.warehouse.e2e.LogisticsE2EFixture.DELIVERY_MISSED_SEED;
import static com.warehouse.e2e.LogisticsE2EFixture.MISSED_SHIPMENT_TRACKING_NUMBER;
import static com.warehouse.e2e.LogisticsE2EFixture.TERMINAL_DEVICE_ID;
import static com.warehouse.e2e.LogisticsE2EFixture.TERMINAL_DEVICE_SEED;
import static org.assertj.core.api.Assertions.assertThat;

import java.util.Map;
import java.util.UUID;

import javax.sql.DataSource;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.springframework.boot.test.web.server.LocalServerPort;

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class DeliveryMissedE2ETest extends AbstractE2ETest {

    private TerminalSoapClient.SoapResponse response;

    DeliveryMissedE2ETest(@LocalServerPort final int serverPort, final DataSource dataSource) {
        super(serverPort, dataSource);
    }

    @BeforeAll
    void reportMissedDeliveryFromTerminal() {
        executeSqlScript(TERMINAL_DEVICE_SEED);
        executeSqlScript(DELIVERY_MISSED_SEED);

        response = terminalSoapClient.sendMissedRequest(
                LogisticsE2EFixture.deliveryMissedRequest(MISSED_SHIPMENT_TRACKING_NUMBER));
    }

    @Test
    void shouldAcceptMissedReportOfKnownShipment() {
        assertThat(response.statusCode()).as("SOAP response: %s", response.body()).isEqualTo(200);
        assertThat(response.count("Fault")).isZero();
        assertThat(response.text("MissedResponse/ProcessId")).isNotBlank();
        assertThat(response.count("DeliveryMissedResponseDetail")).isEqualTo(1);
    }

    @Test
    void shouldFinishMissedProcessAsSuccess() {
        final Map<String, Object> processLog = jdbcClient.sql("""
                        SELECT status, fault_description, device_id
                        FROM process_logs
                        WHERE process_id = :processId
                        """)
                .param("processId", UUID.fromString(response.text("MissedResponse/ProcessId")))
                .query()
                .singleRow();

        assertThat(processLog.get("status")).isEqualTo("SUCCESS");
        assertThat(processLog.get("fault_description")).isNull();
        assertThat(processLog.get("device_id")).isEqualTo(TERMINAL_DEVICE_ID.value());
    }
}
