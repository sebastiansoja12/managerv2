package com.warehouse.e2e.billing;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;

import java.net.http.HttpResponse;
import java.time.Duration;

import javax.sql.DataSource;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.TestMethodOrder;
import org.springframework.boot.test.web.server.LocalServerPort;

import com.warehouse.e2e.AbstractE2ETest;
import com.warehouse.e2e.base.E2EOperators;
import com.warehouse.e2e.base.E2ERequests;
import com.warehouse.e2e.base.E2EUser;
import com.warehouse.e2e.client.ManagerSessionClient;

import tools.jackson.databind.JsonNode;

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class BillingE2ETest extends AbstractE2ETest {

    private static final Duration EVENT_TIMEOUT = Duration.ofSeconds(30);

    private final String restUrl;

    private ManagerSessionClient platformOwner;

    private ManagerSessionClient admin;

    private ManagerSessionClient user;

    private String paidShipmentId;

    private String paidPriceQuoteId;

    BillingE2ETest(@LocalServerPort final int serverPort, final DataSource dataSource) {
        super(serverPort, dataSource);
        this.restUrl = "http://localhost:" + serverPort + "/v1/api";
    }

    @BeforeAll
    void seedAndLogin() {
        executeSqlScript(E2EOperators.TWO_OPERATORS_SEED);
        platformOwner = ManagerSessionClient.anonymous(restUrl)
                .loginPlatformOwner(E2EOperators.PLATFORM_OWNER_USERNAME, E2EUser.PASSWORD);
        admin = ManagerSessionClient.loggedIn(restUrl, E2EUser.OPERATOR_B_ADMIN);
        user = ManagerSessionClient.loggedIn(restUrl, E2EUser.OPERATOR_B_USER);
        assertThat(platformOwner.put(paymentsPath(), "{\"paymentsEnabled\":false}").statusCode()).isEqualTo(200);
    }

    @AfterAll
    void turnPaymentsOff() {
        platformOwner.put(paymentsPath(), "{\"paymentsEnabled\":false}");
    }

    @Test
    @Order(1)
    void shouldNotLetOrganizationAdminTurnPaymentsOn() {
        final HttpResponse<String> response = admin.put(paymentsPath(), "{\"paymentsEnabled\":true}");

        assertThat(response.statusCode()).isIn(401, 403);
        assertThat(paymentsEnabled()).isFalse();
    }

    @Test
    @Order(2)
    void shouldLetPlatformOwnerTurnPaymentsOn() {
        final HttpResponse<String> response = platformOwner.put(paymentsPath(), "{\"paymentsEnabled\":true}");

        assertThat(response.statusCode()).as(response.body()).isEqualTo(200);
        assertThat(platformOwner.json(response).get("paymentConfiguration").get("paymentsEnabled").asBoolean()).isTrue();
        assertThat(paymentsEnabled()).isTrue();
    }

    @Test
    @Order(3)
    void shouldKeepPaymentsOnWhenOperatorSavesPaymentSection() {
        final JsonNode paymentConfiguration = admin.json(admin.get("/operator-configurations/shipment"))
                .get("paymentConfiguration");
        final String request = paymentConfiguration.toString().replace("\"paymentsEnabled\":true", "\"paymentsEnabled\":false");

        final HttpResponse<String> response = ManagerSessionClient.loggedIn(restUrl, E2EUser.OPERATOR_B_SUPERADMIN)
                .put("/operator-configurations/shipment/payments", request);

        assertThat(response.statusCode()).as(response.body()).isEqualTo(200);
        assertThat(paymentsEnabled()).isTrue();
    }

    @Test
    @Order(4)
    void shouldLetManagerReplacePriceListAndEveryoneQuote() {
        final HttpResponse<String> forbidden = user.put("/billing/price-list", E2ERequests.PRICE_LIST);
        final HttpResponse<String> replaced = admin.put("/billing/price-list", E2ERequests.PRICE_LIST);
        final HttpResponse<String> quote = user.post("/billing/quotes", E2ERequests.QUOTE);

        assertThat(forbidden.statusCode()).isEqualTo(403);
        assertThat(replaced.statusCode()).as(replaced.body()).isEqualTo(200);
        assertThat(quote.statusCode()).as(quote.body()).isEqualTo(200);
        assertThat(user.json(quote).get("net").decimalValue()).isEqualByComparingTo("20.00");
        assertThat(user.json(quote).get("gross").decimalValue()).isEqualByComparingTo("24.60");
    }

    @Test
    @Order(5)
    void shouldCreateUnpaidShipmentWithPriceFromPriceList() {
        final HttpResponse<String> created = admin.post("/shipments",
                E2ERequests.shipment("Billing").replaceFirst("\\{", "{\"buyerTaxId\":\"525-000-00-00\","));
        assertThat(created.statusCode()).as(created.body()).isEqualTo(200);
        final String trackingNumber = admin.json(created).get("trackingNumber").asString();
        paidShipmentId = admin.json(admin.get("/shipments/tracking-numbers/" + trackingNumber))
                .get("shipmentId").get("value").asString();

        final JsonNode shipment = shipment(paidShipmentId);

        assertThat(shipment.get("paymentState").asString()).isEqualTo("UNPAID");
        assertThat(shipment.get("price").get("amount").decimalValue()).isEqualByComparingTo("24.60");
        paidPriceQuoteId = shipment.get("priceQuoteId").get("value").asString();
        await().atMost(EVENT_TIMEOUT).untilAsserted(() -> {
            final JsonNode payment = payment();
            assertThat(payment).isNotNull();
            assertThat(payment.get("status").asString()).isEqualTo("PENDING");
        });
        final JsonNode invoice = invoice(paidPriceQuoteId);
        assertThat(invoice.get("status").asString()).isEqualTo("UNPAID");
        assertThat(invoice.get("buyer").get("taxId").asString()).isEqualTo("5250000000");
        assertThat(invoice.get("paymentDeadline").isNull()).isFalse();
        assertThat(invoice.get("paymentId").isNull()).isTrue();
    }

    @Test
    @Order(6)
    void shouldRecordCounterPaymentAndMarkShipmentPaid() {
        final HttpResponse<String> response = user.post("/billing/quotes/" + paidPriceQuoteId + "/counter-payment",
                "{\"method\":\"CASH\",\"buyerTaxId\":null}");

        assertThat(response.statusCode()).as(response.body()).isEqualTo(200);
        assertThat(user.json(response).get("status").asString()).isEqualTo("PAID");
        await().atMost(EVENT_TIMEOUT).untilAsserted(() ->
                assertThat(shipment(paidShipmentId).get("paymentState").asString()).isEqualTo("PAID"));
    }

    @Test
    @Order(7)
    void shouldNotChargeTwiceForTheSameQuote() {
        final HttpResponse<String> response = user.post("/billing/quotes/" + paidPriceQuoteId + "/counter-payment",
                "{\"method\":\"CARD\",\"buyerTaxId\":null}");

        assertThat(response.statusCode()).as(response.body()).isIn(200, 409);
        assertThat(payment().get("method").asString()).isEqualTo("CASH");
    }

    @Test
    @Order(8)
    void shouldIssueDownloadableInvoiceForPaidShipment() {
        await().atMost(EVENT_TIMEOUT).untilAsserted(() ->
                assertThat(user.json(user.get("/billing/invoices?priceQuoteId=" + paidPriceQuoteId))
                        .get("invoices").size()).isEqualTo(1));
        final JsonNode invoice = user.json(user.get("/billing/invoices?priceQuoteId=" + paidPriceQuoteId)).get("invoices").get(0);

        assertThat(invoice.get("type").asString()).isEqualTo("INVOICE");
        assertThat(invoice.get("gross").decimalValue()).isEqualByComparingTo("24.60");
        await().atMost(EVENT_TIMEOUT).untilAsserted(() -> {
            final JsonNode paid = invoice(paidPriceQuoteId);
            assertThat(paid.get("status").asString()).isEqualTo("PAID");
            assertThat(paid.get("paymentMethod").asString()).isEqualTo("CASH");
            assertThat(paid.get("paymentId").get("value").asString()).isEqualTo(payment().get("paymentId").get("value").asString());
        });
        final HttpResponse<String> details = user.get("/billing/invoices/" + invoice.get("invoiceId").get("value").asString());
        assertThat(details.statusCode()).as(details.body()).isEqualTo(200);
        assertThat(user.json(details).get("number").asString()).isEqualTo(invoice.get("number").asString());
        await().atMost(EVENT_TIMEOUT).untilAsserted(() -> {
            final HttpResponse<String> pdf = user.get("/billing/invoices/" + invoice.get("invoiceId").get("value").asString() + "/pdf");
            assertThat(pdf.statusCode()).isEqualTo(200);
            assertThat(pdf.headers().firstValue("Content-Type")).hasValue("application/pdf");
        });
    }

    @Test
    @Order(9)
    void shouldListPaymentsAndInvoicesWithoutFilters() {
        final HttpResponse<String> payments = user.get("/billing/payments?page=0&size=20");
        final HttpResponse<String> invoices = user.get("/billing/invoices?page=0&size=20");

        assertThat(payments.statusCode()).as(payments.body()).isEqualTo(200);
        assertThat(payments.body()).contains(paidPriceQuoteId);
        assertThat(invoices.statusCode()).as(invoices.body()).isEqualTo(200);
        assertThat(user.json(invoices).get("invoices").size()).isPositive();
    }

    @Test
    @Order(10)
    void shouldHidePaymentsOfAnotherOperator() {
        final HttpResponse<String> response = ManagerSessionClient.loggedIn(restUrl, E2EUser.OPERATOR_A_ADMIN)
                .get("/billing/payments?priceQuoteId=" + paidPriceQuoteId);

        assertThat(response.statusCode()).isEqualTo(200);
        assertThat(user.json(response).get("payments").size()).isZero();
    }

    @Test
    @Order(11)
    void shouldLetOnlyManagersRefundManually() {
        final String paymentId = payment().get("paymentId").get("value").asString();

        final HttpResponse<String> forbidden = user.post("/billing/payments/" + paymentId + "/refund", "{}");
        final HttpResponse<String> refund = admin.post("/billing/payments/" + paymentId + "/refund", "{}");

        assertThat(forbidden.statusCode()).isEqualTo(403);
        assertThat(refund.statusCode()).as(refund.body()).isEqualTo(200);
        assertThat(admin.json(refund).get("status").asString()).isEqualTo("REFUND_PENDING");
    }

    @Test
    @Order(12)
    void shouldCorrectUnpaidInvoiceWhenShipmentIsCanceled() {
        final HttpResponse<String> created = admin.post("/shipments", E2ERequests.shipment("BillingCancel"));
        assertThat(created.statusCode()).as(created.body()).isEqualTo(200);
        final String trackingNumber = admin.json(created).get("trackingNumber").asString();
        final String priceQuoteId = admin.json(admin.get("/shipments/tracking-numbers/" + trackingNumber))
                .get("priceQuoteId").get("value").asString();
        await().atMost(EVENT_TIMEOUT).untilAsserted(() ->
                assertThat(invoice(priceQuoteId).get("status").asString()).isEqualTo("UNPAID"));

        final HttpResponse<String> canceled = admin.put("/shipments/tracking-numbers/" + trackingNumber + "/cancel", "{}");

        assertThat(canceled.statusCode()).as(canceled.body()).isEqualTo(200);
        await().atMost(EVENT_TIMEOUT).untilAsserted(() -> {
            final JsonNode invoices = user.json(user.get("/billing/invoices?priceQuoteId=" + priceQuoteId)).get("invoices");
            assertThat(invoices.size()).isEqualTo(2);
            assertThat(invoice(priceQuoteId).get("status").asString()).isEqualTo("CORRECTED");
        });
    }

    private JsonNode invoice(final String priceQuoteId) {
        final JsonNode invoices = user.json(user.get("/billing/invoices?priceQuoteId=" + priceQuoteId)).get("invoices");
        for (int index = 0; index < invoices.size(); index++) {
            if ("INVOICE".equals(invoices.get(index).get("type").asString())) {
                return invoices.get(index);
            }
        }
        throw new AssertionError("Invoice of price quote " + priceQuoteId + " was not issued");
    }

    private String paymentsPath() {
        return "/operators/" + E2EOperators.OPERATOR_B.value() + "/settings/payments";
    }

    private boolean paymentsEnabled() {
        return platformOwner.json(platformOwner.get("/operators/" + E2EOperators.OPERATOR_B.value() + "/settings/shipment"))
                .get("paymentConfiguration").get("paymentsEnabled").asBoolean();
    }

    private JsonNode shipment(final String shipmentId) {
        return admin.json(admin.get("/shipments/" + shipmentId));
    }

    private JsonNode payment() {
        return user.json(user.get("/billing/payments?priceQuoteId=" + paidPriceQuoteId)).get("payments").get(0);
    }
}
