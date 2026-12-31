package com.warehouse.e2e.shipment;

import static org.assertj.core.api.Assertions.assertThat;

import java.net.http.HttpResponse;
import java.time.Duration;

import javax.sql.DataSource;

import org.awaitility.Awaitility;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.springframework.boot.test.web.server.LocalServerPort;

import com.warehouse.e2e.AbstractE2ETest;
import com.warehouse.e2e.base.E2ETenants;
import com.warehouse.e2e.base.E2ERequests;
import com.warehouse.e2e.base.E2EUser;
import com.warehouse.e2e.client.ManagerSessionClient;

import tools.jackson.databind.JsonNode;

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class ShipmentLifecycleE2ETest extends AbstractE2ETest {

    private final String restUrl;

    private ManagerSessionClient manager;

    ShipmentLifecycleE2ETest(@LocalServerPort final int serverPort, final DataSource dataSource) {
        super(serverPort, dataSource);
        this.restUrl = "http://localhost:" + serverPort + "/v1/api";
    }

    @BeforeAll
    void seedAndLogin() {
        executeSqlScript(E2ETenants.TWO_TENANTS_SEED);
        manager = ManagerSessionClient.loggedIn(restUrl, E2EUser.TENANT_A_MANAGER);
    }

    @Test
    void shouldCreateShipmentWithoutPaymentWhenPaymentsAreOff() {
        final JsonNode created = create("Lifecycle");

        final JsonNode shipment = manager.json(manager.get("/shipments/" + created.get("shipmentId").asString()));

        assertThat(shipment.get("trackingNumber").toString()).contains(created.get("trackingNumber").asString());
        assertThat(shipment.get("shipmentStatus").asString()).isIn("CREATED", "PREPARED");
        assertThat(shipment.get("paymentState").asString()).isEqualTo("NOT_REQUIRED");
        assertThat(shipment.get("priceQuoteId").isNull()).isTrue();
    }

    @Test
    void shouldListDeliveryOfCreatedShipment() {
        final String shipmentId = create("NewDelivery").get("shipmentId").asString();

        final JsonNode delivery = Awaitility.await().atMost(Duration.ofSeconds(30)).until(
                () -> manager.json(manager.get("/v2/deliveries/query?text=" + shipmentId)).get("items").path(0),
                item -> !item.isMissingNode());

        assertThat(delivery.get("target").get("id").asString()).isEqualTo(shipmentId);
        assertThat(delivery.get("status").asString()).isEqualTo("CREATED");
        final JsonNode details = manager.json(manager.get("/v2/deliveries/"
                + delivery.get("id").get("value").asString()));
        assertThat(details.get("steps").size()).isEqualTo(1);
    }

    @Test
    void shouldFindCreatedShipmentByTrackingNumber() {
        final JsonNode created = create("Tracking");

        final HttpResponse<String> response = manager.get("/shipments/tracking-numbers/"
                + created.get("trackingNumber").asString());

        assertThat(response.statusCode()).as(response.body()).isEqualTo(200);
        assertThat(response.body()).contains(created.get("shipmentId").asString());
    }

    @Test
    void shouldReturnOnlyTrackingNumberWhenShipmentIsCreated() {
        final HttpResponse<String> response = manager.post("/shipments", E2ERequests.shipment("OnlyTracking"));

        assertThat(response.statusCode()).as(response.body()).isEqualTo(200);
        assertThat(manager.json(response).propertyNames()).containsExactly("trackingNumber");
    }

    @Test
    void shouldCancelShipmentByTrackingNumber() {
        final String trackingNumber = create("CancelByTracking").get("trackingNumber").asString();

        final HttpResponse<String> cancel = manager.put("/shipments/tracking-numbers/" + trackingNumber + "/cancel",
                "{}");

        assertThat(cancel.statusCode()).as(cancel.body()).isEqualTo(200);
        assertThat(manager.json(manager.get("/shipments/tracking-numbers/" + trackingNumber))
                .get("shipmentStatus").asString()).isEqualTo("CANCELED");
    }

    @Test
    void shouldHideCreatedShipmentFromAnotherTenant() {
        final JsonNode created = create("Isolation");

        final HttpResponse<String> response = ManagerSessionClient.loggedIn(restUrl, E2EUser.TENANT_B_ADMIN)
                .get("/shipments/" + created.get("shipmentId").asString());

        assertThat(response.statusCode()).as(response.body()).isEqualTo(404);
    }

    @Test
    void shouldCancelShipment() {
        final String shipmentId = create("Cancel").get("shipmentId").asString();

        final HttpResponse<String> cancel = manager.put("/shipments/cancel/" + shipmentId, "{}");

        assertThat(cancel.statusCode()).as(cancel.body()).isEqualTo(200);
        assertThat(manager.json(manager.get("/shipments/" + shipmentId)).get("shipmentStatus").asString())
                .isEqualTo("CANCELED");
    }

    @Test
    void shouldNotLetUserWithoutPermissionsCancelShipment() {
        final String shipmentId = create("NoPermission").get("shipmentId").asString();

        final HttpResponse<String> cancel = ManagerSessionClient.loggedIn(restUrl, E2EUser.TENANT_A_USER)
                .put("/shipments/cancel/" + shipmentId, "{}");

        assertThat(cancel.statusCode()).isEqualTo(403);
        assertThat(manager.json(manager.get("/shipments/" + shipmentId)).get("shipmentStatus").asString())
                .isNotEqualTo("CANCELED");
    }

    @Test
    void shouldRejectShipmentWithoutRecipient() {
        final HttpResponse<String> response = manager.post("/shipments",
                E2ERequests.shipment("Missing").replaceFirst("\"recipient\": \\{[^}]*},", ""));

        assertThat(response.statusCode()).as(response.body()).isEqualTo(400);
    }

    @Test
    void shouldRejectShipmentWhenRecipientCityDoesNotMatchPostalCode() {
        final HttpResponse<String> response = manager.post("/shipments",
                E2ERequests.shipment("Mismatch").replace("\"postalCode\": \"40-002\"", "\"postalCode\": \"00-002\""));

        assertThat(response.statusCode()).as(response.body()).isEqualTo(400);
        assertThat(manager.json(response).get("properties").get("code").asString())
                .isEqualTo("RECIPIENT_CITY_POSTAL_CODE_MISMATCH");
    }

    private JsonNode create(final String recipientLastName) {
        final HttpResponse<String> response = manager.post("/shipments", E2ERequests.shipment(recipientLastName));
        assertThat(response.statusCode()).as("create shipment: %s", response.body()).isEqualTo(200);
        final String trackingNumber = manager.json(response).get("trackingNumber").asString();
        final JsonNode shipment = manager.json(manager.get("/shipments/tracking-numbers/" + trackingNumber));
        return manager.json("{\"shipmentId\":\"" + shipment.get("shipmentId").get("value").asString()
                + "\",\"trackingNumber\":\"" + trackingNumber + "\"}");
    }
}
