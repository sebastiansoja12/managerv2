package com.warehouse.e2e;

import static com.warehouse.e2e.LogisticsE2EFixture.DELIVERY_MISSED_SEED;
import static com.warehouse.e2e.LogisticsE2EFixture.MISSED_SHIPMENT_TRACKING_NUMBER;
import static com.warehouse.e2e.LogisticsE2EFixture.TERMINAL_DEVICE_SEED;
import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.Map;
import java.util.UUID;

import javax.sql.DataSource;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.springframework.boot.test.web.server.LocalServerPort;

import com.warehouse.commonassets.identificator.DeviceId;
import com.warehouse.commonassets.identificator.TrackingNumber;

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class DeliveryMissedE2ETest extends AbstractE2ETest {

    private static final String COURIER_WITH_OPERATOR_LIMIT = "0031";

    private static final String COURIER_WITH_SINGLE_ATTEMPT = "0032";

    private static final DeviceId COURIER_DEVICE_ID = new DeviceId("TL:e2e-courier-0031");

    private TerminalSoapClient.SoapResponse response;

    DeliveryMissedE2ETest(@LocalServerPort final int serverPort, final DataSource dataSource) {
        super(serverPort, dataSource);
    }

    @BeforeAll
    void reportMissedDeliveryFromTerminal() {
        executeSqlScript(TERMINAL_DEVICE_SEED);
        executeSqlScript(DELIVERY_MISSED_SEED);

        response = reportMissed(COURIER_WITH_OPERATOR_LIMIT, MISSED_SHIPMENT_TRACKING_NUMBER);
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
        assertThat(processLog.get("device_id")).isEqualTo(COURIER_DEVICE_ID.value());
    }

    @Test
    void shouldCountReportRepeatedTheSameDayOnce() {
        final TrackingNumber missed = new TrackingNumber("E2E-MISSED-0501");

        assertAttempt(reportMissed(COURIER_WITH_OPERATOR_LIMIT, missed), missed, "1", "2");
        assertAttempt(reportMissed(COURIER_WITH_OPERATOR_LIMIT, missed), missed, "1", "2");

        assertThat(savedAttempts(missed)).containsExactly(1);
    }

    @Test
    void shouldSaveNextAttemptOnAnotherDay() {
        final TrackingNumber missedBefore = new TrackingNumber("E2E-MISSED-0502");

        assertAttempt(reportMissed(COURIER_WITH_OPERATOR_LIMIT, missedBefore), missedBefore, "2", "2");

        assertThat(savedAttempts(missedBefore)).containsExactly(1, 2);
    }

    @Test
    void shouldUseCourierLimitWhenItIsLowerThanOperatorLimit() {
        final TrackingNumber missed = new TrackingNumber("E2E-MISSED-0505");

        assertAttempt(reportMissed(COURIER_WITH_SINGLE_ATTEMPT, missed), missed, "1", "1");
    }

    @Test
    void shouldRefuseToSendOutOnlyShipmentThatReachedAttemptLimit() {
        final TrackingNumber exhausted = new TrackingNumber("E2E-MISSED-0503");
        final TrackingNumber untried = new TrackingNumber("E2E-MISSED-0504");

        final TerminalSoapClient.SoapResponse outForDelivery = terminalSoapClient.sendOutForDeliveryRequest(
                LogisticsE2EFixture.outForDeliveryRequest(COURIER_WITH_OPERATOR_LIMIT, List.of(exhausted, untried)));

        assertThat(outForDelivery.elements("OutForDeliveryResponseDetails/OutForDeliveryResponseDetail"))
                .as("SOAP response: %s", outForDelivery.body())
                .containsExactly(
                        Map.of("TrackingNumber", exhausted.value(), "Success", "false", "ErrorMessage",
                                "Shipment 900000503 has reached the delivery attempt limit"),
                        Map.of("TrackingNumber", untried.value(), "Success", "true"));
        assertThat(shipmentStatus(exhausted)).isEqualTo("ACCEPTED");
        assertThat(shipmentStatus(untried)).isEqualTo("OUT_FOR_DELIVERY");
    }

    private TerminalSoapClient.SoapResponse reportMissed(final String courierNumber,
                                                         final TrackingNumber trackingNumber) {
        return terminalSoapClient.sendMissedRequest(
                LogisticsE2EFixture.courierMissedRequest(courierNumber, trackingNumber));
    }

    private void assertAttempt(final TerminalSoapClient.SoapResponse missedResponse,
                               final TrackingNumber trackingNumber, final String attemptNumber, final String limit) {
        assertThat(missedResponse.elements("DeliveryMissedResponseDetails/DeliveryMissedResponseDetail"))
                .as("SOAP response: %s", missedResponse.body())
                .containsExactly(Map.of("TrackingNumber", trackingNumber.value(),
                        "DeliveryAttemptNumber", attemptNumber, "MaxDeliveryAttempts", limit));
    }

    private List<Integer> savedAttempts(final TrackingNumber trackingNumber) {
        return jdbcClient.sql("""
                        SELECT missed.delivery_attempt_number
                        FROM delivery_missed_details missed
                        JOIN shipment ON shipment.shipment_id = missed.shipment_id
                        WHERE shipment.tracking_number = :trackingNumber
                          AND missed.operator_id = 1
                        ORDER BY missed.delivery_attempt_number
                        """)
                .param("trackingNumber", trackingNumber.value())
                .query(Integer.class)
                .list();
    }

    private String shipmentStatus(final TrackingNumber trackingNumber) {
        return jdbcClient.sql("SELECT status FROM shipment WHERE tracking_number = :trackingNumber")
                .param("trackingNumber", trackingNumber.value())
                .query(String.class)
                .single();
    }
}
