package com.warehouse.e2e;

import static com.warehouse.e2e.LogisticsE2EFixture.HANDOVER_PLACE_SEED;
import static com.warehouse.e2e.LogisticsE2EFixture.TERMINAL_DEVICE_SEED;
import static com.warehouse.e2e.LogisticsE2EFixture.handoverDetail;
import static com.warehouse.e2e.LogisticsE2EFixture.handoverRequestAt;
import static com.warehouse.e2e.LogisticsE2EFixture.signedHandoverRequest;
import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;

import java.time.Duration;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

import javax.sql.DataSource;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.springframework.boot.test.web.server.LocalServerPort;

import com.warehouse.commonassets.identificator.TrackingNumber;

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class HandoverPlaceE2ETest extends AbstractE2ETest {

    private static final Duration ASYNC_TIMEOUT = Duration.ofSeconds(30);

    private static final String COURIER = "0024";

    HandoverPlaceE2ETest(@LocalServerPort final int serverPort, final DataSource dataSource) {
        super(serverPort, dataSource);
    }

    @BeforeAll
    void seed() {
        executeSqlScript(TERMINAL_DEVICE_SEED);
        executeSqlScript(HANDOVER_PLACE_SEED);
    }

    @AfterEach
    void restoreOperatorSettings() {
        allowPlaces(false, false);
    }

    @Test
    void shouldRefuseHandoverToNeighbourWhenOperatorDoesNotAllowIt() {
        final TrackingNumber trackingNumber = new TrackingNumber("E2E-PLACE-0501");

        final TerminalSoapClient.SoapResponse response = sendHandover(
                handoverRequestAt("NEIGHBOUR", null, COURIER, true, handoverDetail(trackingNumber, "SCANNED")));

        assertThat(details(response)).containsExactly(Map.of("TrackingNumber", trackingNumber.value(),
                "Success", "false", "ErrorCode", "NEIGHBOUR_DELIVERY_NOT_ALLOWED",
                "ErrorMessage", "Operator does not allow handing shipments over to a neighbour"));
        assertThat(shipmentStatus(trackingNumber)).isEqualTo("OUT_FOR_DELIVERY");
    }

    @Test
    void shouldRefuseLeavingShipmentInSafePlaceWhenOperatorDoesNotAllowIt() {
        final TrackingNumber trackingNumber = new TrackingNumber("E2E-PLACE-0502");

        final TerminalSoapClient.SoapResponse response = sendHandover(
                handoverRequestAt("SAFE_PLACE", "za furtką", COURIER, false,
                        handoverDetail(trackingNumber, "SCANNED")));

        assertThat(details(response)).containsExactly(Map.of("TrackingNumber", trackingNumber.value(),
                "Success", "false", "ErrorCode", "SAFE_PLACE_DELIVERY_NOT_ALLOWED",
                "ErrorMessage", "Operator does not allow leaving shipments in a safe place"));
        assertThat(shipmentStatus(trackingNumber)).isEqualTo("OUT_FOR_DELIVERY");
    }

    @Test
    void shouldHandOverToNeighbourAndRecordPlaceWhenOperatorAllowsIt() {
        allowPlaces(true, false);
        final TrackingNumber trackingNumber = new TrackingNumber("E2E-PLACE-0503");

        final TerminalSoapClient.SoapResponse response = sendHandover(
                handoverRequestAt("NEIGHBOUR", "nr 5", COURIER, true, handoverDetail(trackingNumber, "SCANNED")));

        assertThat(response.text("HandoverResponse/Success")).isEqualTo("true");
        assertDeliveredAt(trackingNumber, Arrays.asList("NEIGHBOUR", "Ewa Sąsiadka", "nr 5"));
        assertDeliveredEventReceipt(trackingNumber, Map.of("handoverPlace", "NEIGHBOUR",
                "receivedBy", "Ewa Sąsiadka", "note", "nr 5"));
    }

    @Test
    void shouldLeaveShipmentInSafePlaceWithoutSignatureWhenOperatorAllowsIt() {
        allowPlaces(false, true);
        final TrackingNumber trackingNumber = new TrackingNumber("E2E-PLACE-0504");

        final TerminalSoapClient.SoapResponse response = sendHandover(
                handoverRequestAt("SAFE_PLACE", "za furtką", COURIER, false,
                        handoverDetail(trackingNumber, "SCANNED")));

        assertThat(response.text("HandoverResponse/Success")).isEqualTo("true");
        assertDeliveredAt(trackingNumber, Arrays.asList("SAFE_PLACE", null, "za furtką"));
        assertDeliveredEventReceipt(trackingNumber, Map.of("handoverPlace", "SAFE_PLACE", "note", "za furtką"));
    }

    @Test
    void shouldRefuseSafePlaceWithoutDescription() {
        allowPlaces(false, true);
        final TrackingNumber trackingNumber = new TrackingNumber("E2E-PLACE-0506");

        final TerminalSoapClient.SoapResponse response = sendHandover(
                handoverRequestAt("SAFE_PLACE", null, COURIER, false, handoverDetail(trackingNumber, "SCANNED")));

        assertThat(details(response)).containsExactly(Map.of("TrackingNumber", trackingNumber.value(),
                "Success", "false", "ErrorCode", "MISSING_SAFE_PLACE_DESCRIPTION",
                "ErrorMessage", "Describe the safe place where the shipment was left"));
        assertThat(shipmentStatus(trackingNumber)).isEqualTo("OUT_FOR_DELIVERY");
    }

    @Test
    void shouldHandOverToRecipientFromTerminalThatSendsNoPlace() {
        allowPlaces(true, true);
        final TrackingNumber trackingNumber = new TrackingNumber("E2E-PLACE-0505");

        final TerminalSoapClient.SoapResponse response = sendHandover(
                signedHandoverRequest(COURIER, handoverDetail(trackingNumber, "SCANNED")));

        assertThat(response.text("HandoverResponse/Success")).isEqualTo("true");
        assertDeliveredAt(trackingNumber, Arrays.asList("RECIPIENT", "Anna Odbiorca", null));
        assertDeliveredEventReceipt(trackingNumber, Map.of("handoverPlace", "RECIPIENT", "receivedBy", "Anna Odbiorca"));
    }

    private void allowPlaces(final boolean neighbour, final boolean safePlace) {
        jdbcClient.sql("""
                        UPDATE operator_configurations
                        SET shipment_allow_neighbour_delivery = :neighbour,
                            shipment_allow_safe_place_delivery = :safePlace
                        WHERE operator_id = 1
                        """)
                .param("neighbour", neighbour)
                .param("safePlace", safePlace)
                .update();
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

    private void assertDeliveredEventReceipt(final TrackingNumber trackingNumber,
                                             final Map<String, String> handoverReceipt) {
        await().atMost(ASYNC_TIMEOUT).untilAsserted(() -> assertThat(jdbcClient.sql("""
                        SELECT key, value
                        FROM integration_event_outbox,
                             jsonb_each_text(payload::jsonb -> 'handoverReceipt')
                        WHERE event_type = 'shipment.delivered'
                          AND payload::jsonb -> 'payload' -> 'trackingNumber' ->> 'value' = :trackingNumber
                          AND value IS NOT NULL
                        """)
                .param("trackingNumber", trackingNumber.value())
                .query((row, rowNumber) -> Map.entry(row.getString("key"), row.getString("value")))
                .list()).containsExactlyInAnyOrderElementsOf(handoverReceipt.entrySet()));
    }

    private void assertDeliveredAt(final TrackingNumber trackingNumber, final List<String> handoverReceipt) {
        await().atMost(ASYNC_TIMEOUT).untilAsserted(() -> assertThat(jdbcClient.sql("""
                        SELECT step.handover_place, step.handover_received_by, step.handover_note
                        FROM delivery_step step
                        JOIN delivery ON delivery.id = step.delivery_id
                        JOIN shipment ON shipment.shipment_id = delivery.shipment_id
                        WHERE shipment.tracking_number = :trackingNumber
                          AND step.delivery_status = 'DELIVERED'
                        """)
                .param("trackingNumber", trackingNumber.value())
                .query((row, rowNumber) -> Arrays.asList(row.getString("handover_place"),
                        row.getString("handover_received_by"), row.getString("handover_note")))
                .list()).containsExactly(handoverReceipt));
        assertThat(shipmentStatus(trackingNumber)).isEqualTo("DELIVERY");
    }
}
