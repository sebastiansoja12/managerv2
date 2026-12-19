package com.warehouse.e2e.shipment;

import static org.assertj.core.api.Assertions.assertThat;

import java.net.http.HttpResponse;

import javax.sql.DataSource;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.springframework.boot.test.web.server.LocalServerPort;

import com.warehouse.e2e.AbstractE2ETest;
import com.warehouse.e2e.base.E2EOperators;
import com.warehouse.e2e.base.E2ERequests;
import com.warehouse.e2e.base.E2EUser;
import com.warehouse.e2e.client.ManagerSessionClient;

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class ShipmentValidationRulesE2ETest extends AbstractE2ETest {

    private final String restUrl;

    private StubGeocodingProvider geocodingProvider;

    private ManagerSessionClient superadmin;

    ShipmentValidationRulesE2ETest(@LocalServerPort final int serverPort, final DataSource dataSource) {
        super(serverPort, dataSource);
        this.restUrl = "http://localhost:" + serverPort + "/v1/api";
    }

    @BeforeAll
    void seedAndLogin() {
        executeSqlScript(E2EOperators.TWO_OPERATORS_SEED);
        superadmin = ManagerSessionClient.loggedIn(restUrl, E2EUser.OPERATOR_B_SUPERADMIN);
        geocodingProvider = StubGeocodingProvider.started();
        useStubGeocodingProvider();
    }

    @BeforeEach
    void restoreDefaultRules() {
        geocodingProvider.findNoAddress();
        saveRules(true, false);
    }

    @AfterAll
    void restoreOperator() {
        jdbcClient.sql("DELETE FROM geocoding_configurations WHERE operator_id = :operatorId")
                .param("operatorId", E2EOperators.OPERATOR_B.value())
                .update();
        geocodingProvider.stop();
        saveRules(true, false);
    }

    @Test
    void shouldRejectShipmentWithoutSenderReferenceWhenItIsRequired() {
        saveRules(false, true);

        assertRejected(superadmin.post("/shipments", E2ERequests.shipment("NoReference")), "SENDER_REFERENCE_REQUIRED");
    }

    @Test
    void shouldCreateShipmentWithSenderReferenceWhenItIsRequired() {
        saveRules(false, true);

        assertCreated(superadmin.post("/shipments", E2ERequests.shipment("WithReference")
                .replace("\"contentDescription\"", "\"customerReference\": \"ORDER-42\", \"contentDescription\"")));
    }

    @Test
    void shouldRejectShipmentWhenRecipientAddressIsNotFound() {
        assertRejected(superadmin.post("/shipments", E2ERequests.shipment("UnknownAddress")),
                "RECIPIENT_ADDRESS_NOT_FOUND");
        assertThat(geocodingProvider.requestCount()).isEqualTo(1);
    }

    @Test
    void shouldCreateShipmentWhenAddressValidationIsOff() {
        saveRules(false, false);

        assertCreated(superadmin.post("/shipments", E2ERequests.shipment("AddressNotChecked")));
        assertThat(geocodingProvider.requestCount()).isEqualTo(1);
    }

    @Test
    void shouldCreateShipmentWhenGeocodingProviderIsUnavailable() {
        geocodingProvider.beUnavailable();

        assertCreated(superadmin.post("/shipments", E2ERequests.shipment("ProviderDown")));
        assertThat(geocodingProvider.requestCount()).isPositive();
    }

    private void useStubGeocodingProvider() {
        final HttpResponse<String> response = superadmin.post("/geocoding-configurations",
                "{\"apiKey\": \"e2e\", \"enabled\": true, \"defaultProvider\": true, \"provider\": \"GEOAPIFY\"}");
        assertThat(response.statusCode()).as(response.body()).isEqualTo(200);
        final int updated = jdbcClient.sql("""
                        UPDATE geocoding_configurations SET api_url = :url
                        WHERE operator_id = :operatorId AND provider = 'GEOAPIFY'
                        """)
                .param("url", geocodingProvider.url())
                .param("operatorId", E2EOperators.OPERATOR_B.value())
                .update();
        assertThat(updated).isEqualTo(1);
    }

    private void saveRules(final boolean validateAddressData, final boolean requireSenderReference) {
        final HttpResponse<String> response = superadmin.put("/operator-configurations/shipment/validation", """
                {"validateAddressData": %s, "preventDuplicateTracking": true,
                 "requireSenderReference": %s, "validatePostalCode": true}
                """.formatted(validateAddressData, requireSenderReference));
        assertThat(response.statusCode()).as(response.body()).isEqualTo(200);
    }

    private void assertCreated(final HttpResponse<String> response) {
        assertThat(response.statusCode()).as(response.body()).isEqualTo(200);
        assertThat(superadmin.json(response).get("trackingNumber").asString()).isNotBlank();
    }

    private void assertRejected(final HttpResponse<String> response, final String problemCode) {
        assertThat(response.statusCode()).as(response.body()).isEqualTo(400);
        assertThat(superadmin.json(response).get("properties").get("code").asString()).isEqualTo(problemCode);
    }
}
