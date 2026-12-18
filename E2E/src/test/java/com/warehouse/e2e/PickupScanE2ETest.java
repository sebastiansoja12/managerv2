package com.warehouse.e2e;

import static com.warehouse.e2e.LogisticsE2EFixture.PICKUP_SCAN_SEED;
import static com.warehouse.e2e.LogisticsE2EFixture.TERMINAL_DEVICE_SEED;
import static com.warehouse.e2e.LogisticsE2EFixture.collectDetail;
import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;

import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import javax.sql.DataSource;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.springframework.boot.test.web.server.LocalServerPort;

import com.warehouse.commonassets.identificator.TrackingNumber;

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class PickupScanE2ETest extends AbstractE2ETest {

    private static final Duration ASYNC_TIMEOUT = Duration.ofSeconds(30);

    private static final String COURIER_WITH_DEFAULT_SETTINGS = "0011";

    private static final String COURIER_SKIPPING_INVALID_SHIPMENTS = "0012";

    private static final String COURIER_WITHOUT_PICKUP_SCAN = "0013";

    PickupScanE2ETest(@LocalServerPort final int serverPort, final DataSource dataSource) {
        super(serverPort, dataSource);
    }

    @BeforeAll
    void seed() {
        executeSqlScript(TERMINAL_DEVICE_SEED);
        executeSqlScript(PICKUP_SCAN_SEED);
    }

    @Test
    void shouldCollectScannedShipmentWhenPickupScanIsRequired() {
        final TrackingNumber scanned = new TrackingNumber("E2E-PICKUP-0301");

        final List<Map<String, String>> details = details(
                collect(COURIER_WITH_DEFAULT_SETTINGS, collectDetail(scanned, "SCANNED")));

        assertThat(details).containsExactly(Map.of("TrackingNumber", scanned.value(), "Success", "true"));
        assertThat(shipmentStatus(scanned)).isEqualTo("COLLECTED");
    }

    @Test
    void shouldRejectWholeRequestWithManualShipmentWhenPickupScanIsRequired() {
        final TrackingNumber scanned = new TrackingNumber("E2E-PICKUP-0302");
        final TrackingNumber manual = new TrackingNumber("E2E-PICKUP-0303");

        final TerminalSoapClient.SoapResponse response = collect(COURIER_WITH_DEFAULT_SETTINGS,
                collectDetail(scanned, "SCANNED") + collectDetail(manual, "MANUAL"));

        assertThat(response.text("CollectResponse/Success")).isEqualTo("false");
        assertThat(details(response)).extracting(detail -> detail.get("ErrorCode"))
                .containsExactly("REQUEST_REJECTED", "SCAN_REQUIRED");
        assertThat(shipmentStatus(scanned)).isEqualTo("CREATED");
        assertThat(shipmentStatus(manual)).isEqualTo("CREATED");
        assertRejectionLogged(response, manual, "Shipment must be scanned at pickup");
    }

    @Test
    void shouldRejectOnlyManualShipmentWhenCourierSkipsInvalidShipments() {
        final TrackingNumber scanned = new TrackingNumber("E2E-PICKUP-0304");
        final TrackingNumber manual = new TrackingNumber("E2E-PICKUP-0305");

        final TerminalSoapClient.SoapResponse response = collect(COURIER_SKIPPING_INVALID_SHIPMENTS,
                collectDetail(scanned, "SCANNED") + collectDetail(manual, "MANUAL"));

        assertThat(details(response)).containsExactly(
                Map.of("TrackingNumber", scanned.value(), "Success", "true"),
                Map.of("TrackingNumber", manual.value(), "Success", "false", "ErrorCode", "SCAN_REQUIRED",
                        "ErrorMessage", "Shipment must be scanned at pickup"));
        assertThat(shipmentStatus(scanned)).isEqualTo("COLLECTED");
        assertThat(shipmentStatus(manual)).isEqualTo("CREATED");
        assertRejectionLogged(response, manual, "Shipment must be scanned at pickup");
    }

    @Test
    void shouldCollectManualShipmentWhenPickupScanIsNotRequired() {
        final TrackingNumber manual = new TrackingNumber("E2E-PICKUP-0306");

        final TerminalSoapClient.SoapResponse response = collect(COURIER_WITHOUT_PICKUP_SCAN,
                collectDetail(manual, "MANUAL"));

        assertThat(response.text("CollectResponse/Success")).isEqualTo("true");
        assertThat(shipmentStatus(manual)).isEqualTo("COLLECTED");
    }

    @Test
    void shouldCollectShipmentFromTerminalThatSendsNoIdentificationMethod() {
        final TrackingNumber unknown = new TrackingNumber("E2E-PICKUP-0307");

        final TerminalSoapClient.SoapResponse response = collect(COURIER_WITH_DEFAULT_SETTINGS, collectDetail(unknown));

        assertThat(response.text("CollectResponse/Success")).isEqualTo("true");
        assertThat(shipmentStatus(unknown)).isEqualTo("COLLECTED");
    }

    private TerminalSoapClient.SoapResponse collect(final String courierNumber, final String collectDetails) {
        final TerminalSoapClient.SoapResponse response = terminalSoapClient.sendCollectRequest(
                LogisticsE2EFixture.courierCollectRequest(courierNumber, collectDetails));
        assertThat(response.statusCode()).as("SOAP response: %s", response.body()).isEqualTo(200);
        return response;
    }

    private List<Map<String, String>> details(final TerminalSoapClient.SoapResponse response) {
        return response.elements("CollectResponseDetails/CollectResponseDetail");
    }

    private String shipmentStatus(final TrackingNumber trackingNumber) {
        return jdbcClient.sql("SELECT status FROM shipment WHERE tracking_number = :trackingNumber")
                .param("trackingNumber", trackingNumber.value())
                .query(String.class)
                .single();
    }

    private void assertRejectionLogged(final TerminalSoapClient.SoapResponse response,
                                       final TrackingNumber trackingNumber, final String faultDescription) {
        final UUID processId = UUID.fromString(response.text("CollectResponse/ProcessId"));
        await().atMost(ASYNC_TIMEOUT).untilAsserted(() -> assertThat(jdbcClient.sql("""
                        SELECT fault_description
                        FROM communication_log_details
                        WHERE process_id = :processId
                          AND source_service = 'DELIVERY_OPERATION'
                          AND target_service = 'DELIVERY_OPERATION'
                          AND request LIKE :trackingNumber
                        """)
                .param("processId", processId)
                .param("trackingNumber", "%" + trackingNumber.value() + "%")
                .query(String.class)
                .list()).containsExactly(faultDescription));
    }
}
