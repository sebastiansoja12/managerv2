package com.warehouse.e2e;

import static com.warehouse.e2e.LogisticsE2EFixture.DELIVERY_SCAN_SEED;
import static com.warehouse.e2e.LogisticsE2EFixture.TERMINAL_DEVICE_SEED;
import static com.warehouse.e2e.LogisticsE2EFixture.handoverDetail;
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
class DeliveryScanE2ETest extends AbstractE2ETest {

    private static final Duration ASYNC_TIMEOUT = Duration.ofSeconds(30);

    private static final String COURIER_WITH_DEFAULT_SETTINGS = "0021";

    private static final String COURIER_SKIPPING_INVALID_SHIPMENTS = "0022";

    private static final String COURIER_WITHOUT_DELIVERY_SCAN = "0023";

    DeliveryScanE2ETest(@LocalServerPort final int serverPort, final DataSource dataSource) {
        super(serverPort, dataSource);
    }

    @BeforeAll
    void seed() {
        executeSqlScript(TERMINAL_DEVICE_SEED);
        executeSqlScript(DELIVERY_SCAN_SEED);
    }

    @Test
    void shouldHandOverScannedShipmentWhenDeliveryScanIsRequired() {
        final TrackingNumber scanned = new TrackingNumber("E2E-HANDOVER-0401");

        final List<Map<String, String>> details = details(
                handOver(COURIER_WITH_DEFAULT_SETTINGS, handoverDetail(scanned, "SCANNED")));

        assertThat(details).containsExactly(Map.of("TrackingNumber", scanned.value(), "Success", "true"));
        assertDelivered(scanned);
    }

    @Test
    void shouldRejectWholeRequestWithManualShipmentWhenDeliveryScanIsRequired() {
        final TrackingNumber scanned = new TrackingNumber("E2E-HANDOVER-0402");
        final TrackingNumber manual = new TrackingNumber("E2E-HANDOVER-0403");

        final TerminalSoapClient.SoapResponse response = handOver(COURIER_WITH_DEFAULT_SETTINGS,
                handoverDetail(scanned, "SCANNED") + handoverDetail(manual, "MANUAL"));

        assertThat(response.text("HandoverResponse/Success")).isEqualTo("false");
        assertThat(details(response)).extracting(detail -> detail.get("ErrorCode"))
                .containsExactly("REQUEST_REJECTED", "SCAN_REQUIRED");
        assertThat(shipmentStatus(scanned)).isEqualTo("OUT_FOR_DELIVERY");
        assertThat(shipmentStatus(manual)).isEqualTo("OUT_FOR_DELIVERY");
        assertRejectionLogged(response, manual, "Shipment must be scanned at delivery");
    }

    @Test
    void shouldRejectOnlyManualShipmentWhenCourierSkipsInvalidShipments() {
        final TrackingNumber scanned = new TrackingNumber("E2E-HANDOVER-0404");
        final TrackingNumber manual = new TrackingNumber("E2E-HANDOVER-0405");

        final TerminalSoapClient.SoapResponse response = handOver(COURIER_SKIPPING_INVALID_SHIPMENTS,
                handoverDetail(scanned, "SCANNED") + handoverDetail(manual, "MANUAL"));

        assertThat(details(response)).containsExactly(
                Map.of("TrackingNumber", scanned.value(), "Success", "true"),
                Map.of("TrackingNumber", manual.value(), "Success", "false", "ErrorCode", "SCAN_REQUIRED",
                        "ErrorMessage", "Shipment must be scanned at delivery"));
        assertDelivered(scanned);
        assertThat(shipmentStatus(manual)).isEqualTo("OUT_FOR_DELIVERY");
        assertRejectionLogged(response, manual, "Shipment must be scanned at delivery");
    }

    @Test
    void shouldHandOverManualShipmentWhenDeliveryScanIsNotRequired() {
        final TrackingNumber manual = new TrackingNumber("E2E-HANDOVER-0406");

        final TerminalSoapClient.SoapResponse response = handOver(COURIER_WITHOUT_DELIVERY_SCAN,
                handoverDetail(manual, "MANUAL"));

        assertThat(response.text("HandoverResponse/Success")).isEqualTo("true");
        assertDelivered(manual);
    }

    @Test
    void shouldHandOverShipmentFromTerminalThatSendsNoIdentificationMethod() {
        final TrackingNumber unknown = new TrackingNumber("E2E-HANDOVER-0407");

        final TerminalSoapClient.SoapResponse response = handOver(COURIER_WITH_DEFAULT_SETTINGS, handoverDetail(unknown));

        assertThat(response.text("HandoverResponse/Success")).isEqualTo("true");
        assertDelivered(unknown);
    }

    @Test
    void shouldRejectUnsignedHandoverWhenOperatorRequiresSignature() {
        final TrackingNumber unsigned = new TrackingNumber("E2E-HANDOVER-0408");

        final TerminalSoapClient.SoapResponse response = sendHandover(LogisticsE2EFixture.unsignedHandoverRequest(
                COURIER_WITH_DEFAULT_SETTINGS, handoverDetail(unsigned, "SCANNED")));

        assertThat(details(response)).containsExactly(
                Map.of("TrackingNumber", unsigned.value(), "Success", "false", "ErrorCode", "MISSING_SIGNATURE",
                        "ErrorMessage", "Recipient signature is required"));
        assertThat(shipmentStatus(unsigned)).isEqualTo("OUT_FOR_DELIVERY");
    }

    private TerminalSoapClient.SoapResponse handOver(final String courierNumber, final String handoverDetails) {
        return sendHandover(LogisticsE2EFixture.signedHandoverRequest(courierNumber, handoverDetails));
    }

    private TerminalSoapClient.SoapResponse sendHandover(final String request) {
        final TerminalSoapClient.SoapResponse response = terminalSoapClient.sendHandoverRequest(request);
        assertThat(response.statusCode()).as("SOAP response: %s", response.body()).isEqualTo(200);
        return response;
    }

    private List<Map<String, String>> details(final TerminalSoapClient.SoapResponse response) {
        return response.elements("HandoverResponseDetails/HandoverResponseDetail");
    }

    private String shipmentStatus(final TrackingNumber trackingNumber) {
        return jdbcClient.sql("SELECT status FROM shipment WHERE tracking_number = :trackingNumber")
                .param("trackingNumber", trackingNumber.value())
                .query(String.class)
                .single();
    }

    private void assertDelivered(final TrackingNumber trackingNumber) {
        await().atMost(ASYNC_TIMEOUT)
                .untilAsserted(() -> assertThat(shipmentStatus(trackingNumber)).isEqualTo("DELIVERY"));
    }

    private void assertRejectionLogged(final TerminalSoapClient.SoapResponse response,
                                       final TrackingNumber trackingNumber, final String faultDescription) {
        final UUID processId = UUID.fromString(response.text("HandoverResponse/ProcessId"));
        await().atMost(ASYNC_TIMEOUT).untilAsserted(() -> assertThat(jdbcClient.sql("""
                        SELECT fault_description
                        FROM communication_log_details
                        WHERE process_id = :processId
                          AND source_service = 'DELIVERY_OPERATION'
                          AND target_service = 'DELIVERY_OPERATION'
                          AND exchange_type = 'SHIPMENT_HANDOVER_REJECTION'
                          AND request LIKE :trackingNumber
                        """)
                .param("processId", processId)
                .param("trackingNumber", "%" + trackingNumber.value() + "%")
                .query(String.class)
                .list()).containsExactly(faultDescription));
    }
}
