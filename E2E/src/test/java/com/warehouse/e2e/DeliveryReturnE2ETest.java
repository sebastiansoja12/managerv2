package com.warehouse.e2e;

import static com.warehouse.e2e.LogisticsE2EFixture.DELIVERY_RETURN_SEED;
import static com.warehouse.e2e.LogisticsE2EFixture.RETURNED_DELIVERY_ID;
import static com.warehouse.e2e.LogisticsE2EFixture.RETURNED_SHIPMENT_ID;
import static com.warehouse.e2e.LogisticsE2EFixture.RETURN_SHIPMENT_ID;
import static com.warehouse.e2e.LogisticsE2EFixture.RETURN_SHIPMENT_TRACKING_NUMBER;
import static com.warehouse.e2e.LogisticsE2EFixture.TERMINAL_DEVICE_SEED;
import static com.warehouse.e2e.LogisticsE2EFixture.VALID_RETURN_TOKEN;
import static com.warehouse.e2e.LogisticsE2EFixture.WRONG_TOKEN_DELIVERY_ID;
import static com.warehouse.e2e.LogisticsE2EFixture.WRONG_TOKEN_RETURN_SHIPMENT_TRACKING_NUMBER;
import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import javax.sql.DataSource;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class DeliveryReturnE2ETest extends AbstractE2ETest {

    private static final String WRONG_RETURN_TOKEN = "99999";

    private static final HttpServer RETURN_TOKEN_SERVICE = startReturnTokenService();

    private static final String DETAIL = "ReturnResponse/DeliveryReturnResponseDetails/DeliveryReturnResponseDetail";

    private TerminalSoapClient.SoapResponse wrongTokenResponse;

    private TerminalSoapClient.SoapResponse validTokenResponse;

    DeliveryReturnE2ETest(@LocalServerPort final int serverPort, final DataSource dataSource) {
        super(serverPort, dataSource);
    }

    @DynamicPropertySource
    static void returnTokenService(final DynamicPropertyRegistry registry) {
        final String url = "http://localhost:" + RETURN_TOKEN_SERVICE.getAddress().getPort();
        registry.add("return.url", () -> url);
    }

    @BeforeAll
    void returnShipmentWithWrongTokenFromTerminal() {
        executeSqlScript(TERMINAL_DEVICE_SEED);
        executeSqlScript(DELIVERY_RETURN_SEED);

        wrongTokenResponse = terminalSoapClient.sendReturnRequest(
                LogisticsE2EFixture.deliveryReturnRequest(WRONG_TOKEN_RETURN_SHIPMENT_TRACKING_NUMBER, WRONG_RETURN_TOKEN));

        assertThat(wrongTokenResponse.statusCode()).as("SOAP response: %s", wrongTokenResponse.body()).isEqualTo(200);

        validTokenResponse = terminalSoapClient.sendReturnRequest(
                LogisticsE2EFixture.deliveryReturnRequest(RETURN_SHIPMENT_TRACKING_NUMBER, VALID_RETURN_TOKEN));

        assertThat(validTokenResponse.statusCode()).as("SOAP response: %s", validTokenResponse.body()).isEqualTo(200);
    }

    @Test
    void shouldRespondWithSuccessAndReturnShipmentTrackingNumberForValidReturnToken() {
        assertThat(validTokenResponse.text("ReturnResponse/Success")).as(validTokenResponse.body()).isEqualTo("true");
        assertThat(validTokenResponse.text(DETAIL + "/UpdateStatus")).isEqualTo("OK");
        assertThat(validTokenResponse.text(DETAIL + "/TrackingNumber")).isEqualTo(RETURN_SHIPMENT_TRACKING_NUMBER.value());
        assertThat(validTokenResponse.text(DETAIL + "/NewTrackingNumber")).isEqualTo(RETURN_SHIPMENT_TRACKING_NUMBER.value());
    }

    @Test
    void shouldFinishValidReturnProcessAsSuccess() {
        final Map<String, Object> processLog = processLog(validTokenResponse);

        assertThat(processLog.get("status")).isEqualTo("SUCCESS");
        assertThat(processLog.get("fault_description")).isNull();
    }

    @Test
    void shouldMarkShipmentAsReturnedWithReturnShipmentRelation() {
        final Map<String, Object> shipment = jdbcClient.sql("""
                        SELECT status, shipment_related_id
                        FROM shipment
                        WHERE shipment_id = :shipmentId
                        """)
                .param("shipmentId", RETURNED_SHIPMENT_ID.getValue())
                .query()
                .singleRow();

        assertThat(shipment.get("status")).isEqualTo("RETURN");
        assertThat(shipment.get("shipment_related_id")).isEqualTo(RETURN_SHIPMENT_ID.getValue());
    }

    @Test
    void shouldRecordReturnDeliveryAttempt() {
        assertThat(attempts(RETURNED_DELIVERY_ID)).hasSize(1);
    }

    @AfterAll
    void stopReturnTokenService() {
        RETURN_TOKEN_SERVICE.stop(0);
    }

    @Test
    void shouldNotRecordDeliveryAttemptForWrongReturnToken() {
        assertThat(attempts(WRONG_TOKEN_DELIVERY_ID)).isEmpty();
    }

    @Test
    void shouldRespondWithFailureForWrongReturnToken() {
        assertThat(wrongTokenResponse.text("ReturnResponse/Success")).as(wrongTokenResponse.body()).isEqualTo("false");
        assertThat(wrongTokenResponse.text("ReturnResponse/ErrorMessage")).isEqualTo("Wrong return token");
        assertThat(wrongTokenResponse.text(DETAIL + "/UpdateStatus")).isEqualTo("NOT_OK");
        assertThat(wrongTokenResponse.text(DETAIL + "/ErrorMessage")).isEqualTo("Wrong return token");
    }

    @Test
    void shouldFinishWrongTokenReturnProcessAsFailure() {
        final Map<String, Object> processLog = processLog(wrongTokenResponse);

        assertThat(processLog.get("status")).isEqualTo("FAILURE");
        assertThat(processLog.get("fault_description")).isEqualTo("Wrong return token");
    }

    private Map<String, Object> processLog(final TerminalSoapClient.SoapResponse response) {
        return jdbcClient.sql("""
                        SELECT status, request, response, fault_description
                        FROM process_logs
                        WHERE process_id = :processId
                        """)
                .param("processId", UUID.fromString(response.text("ReturnResponse/ProcessId")))
                .query()
                .singleRow();
    }

    private List<Map<String, Object>> attempts(final String deliveryId) {
        return jdbcClient.sql("""
                        SELECT delivery_status, outcome
                        FROM delivery_step
                        WHERE delivery_id = :deliveryId
                          AND step_number > 1
                        """)
                .param("deliveryId", deliveryId)
                .query()
                .listOfRows();
    }

    private static HttpServer startReturnTokenService() {
        try {
            final HttpServer server = HttpServer.create(new InetSocketAddress("localhost", 0), 0);
            server.createContext("/v1/api/returns/token/validate", DeliveryReturnE2ETest::validateReturnToken);
            server.start();
            return server;
        } catch (final IOException exception) {
            throw new UncheckedIOException(exception);
        }
    }

    private static void validateReturnToken(final HttpExchange exchange) throws IOException {
        final String request = new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
        final boolean valid = request.contains("\"" + VALID_RETURN_TOKEN + "\"");
        respond(exchange, "{\"valid\":" + valid + ",\"message\":" + (valid ? "null" : "\"Wrong return token\"") + "}");
    }

    private static void respond(final HttpExchange exchange, final String json) throws IOException {
        final byte[] response = json.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().add("Content-Type", "application/json");
        exchange.sendResponseHeaders(200, response.length);
        exchange.getResponseBody().write(response);
        exchange.close();
    }
}
