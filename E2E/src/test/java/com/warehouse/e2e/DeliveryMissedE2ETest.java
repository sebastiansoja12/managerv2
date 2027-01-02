package com.warehouse.e2e;

import static com.warehouse.e2e.LogisticsE2EFixture.DELIVERY_MISSED_SEED;
import static com.warehouse.e2e.LogisticsE2EFixture.MISSED_SHIPMENT_TRACKING_NUMBER;
import static com.warehouse.e2e.LogisticsE2EFixture.TERMINAL_DEVICE_SEED;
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
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.boot.test.web.server.LocalServerPort;

import com.warehouse.commonassets.identificator.DeviceId;
import com.warehouse.commonassets.identificator.TrackingNumber;

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
@ExtendWith(OutputCaptureExtension.class)
class DeliveryMissedE2ETest extends AbstractE2ETest {

    private static final Duration ASYNC_TIMEOUT = Duration.ofSeconds(30);

    private static final String COURIER_WITH_TENANT_LIMIT = "0031";

    private static final String COURIER_WITH_SINGLE_ATTEMPT = "0032";

    private static final String WAREHOUSE_WORKER = "0033";

    private static final DeviceId COURIER_DEVICE_ID = new DeviceId("TL:e2e-courier-0031");

    private TerminalSoapClient.SoapResponse response;

    DeliveryMissedE2ETest(@LocalServerPort final int serverPort, final DataSource dataSource) {
        super(serverPort, dataSource);
    }

    @BeforeAll
    void reportMissedDeliveryFromTerminal() {
        executeSqlScript(TERMINAL_DEVICE_SEED);
        executeSqlScript(DELIVERY_MISSED_SEED);

        response = reportMissed(COURIER_WITH_TENANT_LIMIT, MISSED_SHIPMENT_TRACKING_NUMBER);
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

        assertAttempt(reportMissed(COURIER_WITH_TENANT_LIMIT, missed), missed, "1", "2");
        assertAttempt(reportMissed(COURIER_WITH_TENANT_LIMIT, missed), missed, "1", "2");

        assertThat(savedAttempts(missed)).containsExactly(1);
    }

    @Test
    void shouldMailSenderOnceWhenFailedAttemptIsReportedTwiceTheSameDay(final CapturedOutput output) {
        final TrackingNumber missed = new TrackingNumber("E2E-MISSED-0507");

        reportMissed(COURIER_WITH_TENANT_LIMIT, missed);
        reportMissed(COURIER_WITH_TENANT_LIMIT, missed);

        await().atMost(ASYNC_TIMEOUT).untilAsserted(() -> assertThat(output.getAll())
                .contains("e-mail 'Nieudana próba doręczenia przesyłki E2E-MISSED-0507' was not sent"));
        assertThat(jdbcClient.sql("""
                        SELECT COUNT(*)
                        FROM integration_event_outbox
                        WHERE event_type = 'shipment.exception-reported' AND payload LIKE '%E2E-MISSED-0507%'
                        """)
                .query(Integer.class)
                .single()).isEqualTo(1);
        assertThat(shipmentStatus(missed)).isEqualTo("OUT_FOR_DELIVERY");
    }

    @Test
    void shouldSaveNextAttemptOnAnotherDay() {
        final TrackingNumber missedBefore = new TrackingNumber("E2E-MISSED-0502");

        assertAttempt(reportMissed(COURIER_WITH_TENANT_LIMIT, missedBefore), missedBefore, "2", "2");

        assertThat(savedAttempts(missedBefore)).containsExactly(1, 2);
    }

    @Test
    void shouldUseCourierLimitWhenItIsLowerThanTenantLimit() {
        final TrackingNumber missed = new TrackingNumber("E2E-MISSED-0505");

        assertAttempt(reportMissed(COURIER_WITH_SINGLE_ATTEMPT, missed), missed, "1", "1");
    }

    @Test
    void shouldRefuseToSendOutOnlyShipmentThatReachedAttemptLimit() {
        final TrackingNumber exhausted = new TrackingNumber("E2E-MISSED-0503");
        final TrackingNumber untried = new TrackingNumber("E2E-MISSED-0504");

        final TerminalSoapClient.SoapResponse outForDelivery = terminalSoapClient.sendOutForDeliveryRequest(
                LogisticsE2EFixture.outForDeliveryRequest(COURIER_WITH_TENANT_LIMIT, List.of(exhausted, untried)));

        assertThat(outForDelivery.elements("OutForDeliveryResponseDetails/OutForDeliveryResponseDetail"))
                .as("SOAP response: %s", outForDelivery.body())
                .containsExactly(
                        Map.of("TrackingNumber", exhausted.value(), "Success", "false", "ErrorMessage",
                                "Shipment 900000503 has reached the delivery attempt limit"),
                        Map.of("TrackingNumber", untried.value(), "Success", "true"));
        assertThat(shipmentStatus(exhausted)).isEqualTo("ACCEPTED");
        assertThat(shipmentStatus(untried)).isEqualTo("OUT_FOR_DELIVERY");
    }

    @Test
    void shouldSendShipmentOutAgainAfterReturnToDepartmentUntilAttemptLimitIsReached() {
        final TrackingNumber shipment = new TrackingNumber("E2E-MISSED-0506");
        final Map<String, String> sentOut = Map.of("TrackingNumber", shipment.value(), "Success", "true");

        assertThat(sendOut(shipment)).isEqualTo(sentOut);
        awaitDeliverySteps(shipment, "CREATED", "OUT_FOR_DELIVERY");
        assertAttempt(reportMissed(COURIER_WITH_TENANT_LIMIT, shipment), shipment, "1", "2");
        returnToDepartment(shipment);
        awaitDeliverySteps(shipment, "CREATED", "OUT_FOR_DELIVERY", "ATTEMPT_FAILED", "ACCEPTED");
        moveAttemptsToPreviousDay(shipment);

        assertThat(sendOut(shipment)).isEqualTo(sentOut);
        awaitDeliverySteps(shipment, "CREATED", "OUT_FOR_DELIVERY", "ATTEMPT_FAILED", "ACCEPTED", "OUT_FOR_DELIVERY");
        assertAttempt(reportMissed(COURIER_WITH_TENANT_LIMIT, shipment), shipment, "2", "2");
        returnToDepartment(shipment);
        awaitDeliverySteps(shipment, "CREATED", "OUT_FOR_DELIVERY", "ATTEMPT_FAILED", "ACCEPTED", "OUT_FOR_DELIVERY",
                "ATTEMPT_FAILED", "ACCEPTED");

        assertThat(sendOut(shipment)).containsEntry("Success", "false")
                .containsEntry("ErrorMessage", "Shipment 900000506 has reached the delivery attempt limit");
        assertThat(shipmentStatus(shipment)).isEqualTo("ACCEPTED");
        assertThat(savedAttempts(shipment)).containsExactly(1, 2);
    }

    private Map<String, String> sendOut(final TrackingNumber trackingNumber) {
        return terminalSoapClient.sendOutForDeliveryRequest(LogisticsE2EFixture.outForDeliveryRequest(
                        COURIER_WITH_TENANT_LIMIT, List.of(trackingNumber)))
                .elements("OutForDeliveryResponseDetails/OutForDeliveryResponseDetail")
                .getFirst();
    }

    private void returnToDepartment(final TrackingNumber trackingNumber) {
        final TerminalSoapClient.SoapResponse accepted = terminalSoapClient.sendAcceptRequest(
                LogisticsE2EFixture.departmentAcceptRequest(WAREHOUSE_WORKER, trackingNumber));
        assertThat(shipmentStatus(trackingNumber)).as("SOAP response: %s", accepted.body()).isEqualTo("ACCEPTED");
    }

    private void moveAttemptsToPreviousDay(final TrackingNumber trackingNumber) {
        jdbcClient.sql("""
                        UPDATE delivery_missed_details
                        SET created = created - interval '1 day'
                        WHERE shipment_id = (SELECT shipment_id FROM shipment WHERE tracking_number = :trackingNumber)
                        """)
                .param("trackingNumber", trackingNumber.value())
                .update();
    }

    private void awaitDeliverySteps(final TrackingNumber trackingNumber, final String... statuses) {
        await().atMost(ASYNC_TIMEOUT).untilAsserted(() -> assertThat(jdbcClient.sql("""
                        SELECT step.status
                        FROM delivery_steps step
                        JOIN deliveries ON deliveries.id = step.delivery_id
                        JOIN shipment ON CAST(shipment.shipment_id AS VARCHAR) = deliveries.target_id
                        WHERE shipment.tracking_number = :trackingNumber
                        ORDER BY step.step_number
                        """)
                .param("trackingNumber", trackingNumber.value())
                .query(String.class)
                .list()).containsExactly(statuses));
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
                          AND missed.tenant_id = 1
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
