package com.warehouse.e2e;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;

import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import javax.sql.DataSource;

import org.apache.kafka.clients.admin.Admin;
import org.apache.kafka.clients.admin.AdminClientConfig;
import org.apache.kafka.clients.admin.ListOffsetsResult;
import org.apache.kafka.clients.admin.OffsetSpec;
import org.apache.kafka.clients.consumer.OffsetAndMetadata;
import org.apache.kafka.common.TopicPartition;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.boot.test.web.server.LocalServerPort;

import com.warehouse.commonassets.identificator.ShipmentId;
import com.warehouse.commonassets.identificator.TrackingNumber;
import com.warehouse.e2e.base.E2ERequests;
import com.warehouse.e2e.base.E2ETenants;
import com.warehouse.e2e.base.E2EUser;
import com.warehouse.e2e.client.ManagerSessionClient;

import tools.jackson.databind.JsonNode;

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
@ExtendWith(OutputCaptureExtension.class)
class ShipmentExceptionMailE2ETest extends AbstractE2ETest {

    private static final Duration ASYNC_TIMEOUT = Duration.ofSeconds(90);

    private static final String SENDER_EMAIL = "nadawca@manager.local";

    private final String restUrl;

    private ManagerSessionClient superAdmin;

    ShipmentExceptionMailE2ETest(@LocalServerPort final int serverPort, final DataSource dataSource) {
        super(serverPort, dataSource);
        this.restUrl = "http://localhost:" + serverPort + "/v1/api";
    }

    @BeforeAll
    void seedAndLogin() {
        executeSqlScript(E2ETenants.TWO_TENANTS_SEED);
        superAdmin = ManagerSessionClient.loggedIn(restUrl, E2EUser.TENANT_B_SUPERADMIN);
    }

    @BeforeEach
    void notifySender() {
        notifySenderOnException(true);
    }

    @AfterEach
    void restoreDefault() {
        notifySenderOnException(true);
    }

    @ParameterizedTest
    @CsvSource({
            "DAMAGED, Przesyłka %s została uszkodzona",
            "INVALID_ADDRESS, Nieprawidłowy adres przesyłki %s"
    })
    void shouldMailSenderAboutReportedIncident(final String category, final String subject,
                                               final CapturedOutput output) {
        final CreatedShipment shipment = createSentShipment();

        reportIncident(shipment, category);

        awaitMail(output, subject.formatted(shipment.trackingNumber().value()));
    }

    @ParameterizedTest
    @CsvSource({
            "WRITTEN_OFF, LOST, Przesyłka %s zaginęła",
            "RETURN_CREATED, RETURN, Przesyłka %s wraca do Ciebie"
    })
    void shouldMailSenderAboutLostOrReturnedShipment(final String resolution, final String status,
                                                     final String subject, final CapturedOutput output) {
        final CreatedShipment shipment = createSentShipment();

        final String incidentId = reportIncident(shipment, "RETURN".equals(status) ? "INVALID_ADDRESS" : "MISSING");
        resolveIncident(incidentId, resolution);

        awaitMail(output, subject.formatted(shipment.trackingNumber().value()));
        assertThat(statusOf(shipment)).isEqualTo(status);
    }

    @Test
    void shouldNotMailSenderAboutAnyExceptionWhenTenantTurnedItOff(final CapturedOutput output) throws Exception {
        notifySenderOnException(false);
        final CreatedShipment damaged = createSentShipment();
        final CreatedShipment lost = createSentShipment();

        reportIncident(damaged, "DAMAGED");
        resolveIncident(reportIncident(lost, "MISSING"), "WRITTEN_OFF");

        awaitPublished("shipment.exception-reported", damaged, "DAMAGED");
        awaitPublished("shipment.events", lost, "LOST");
        awaitConsumed("shipment.exception-reported", "manager-mail-shipment-exception-reported");
        awaitConsumed("shipment.events", "manager-mail-shipment-status-changed");
        assertThat(output.getAll())
                .doesNotContain("Przesyłka " + damaged.trackingNumber().value() + " została uszkodzona")
                .doesNotContain("Przesyłka " + lost.trackingNumber().value() + " zaginęła");
    }

    private void awaitMail(final CapturedOutput output, final String subject) {
        await().atMost(ASYNC_TIMEOUT).untilAsserted(() -> assertThat(output.getAll())
                .contains("e-mail '" + subject + "' was not sent"));
        assertThat(output.getAll().lines().filter(line -> line.contains(subject)))
                .noneMatch(line -> line.contains(SENDER_EMAIL));
    }

    private void awaitPublished(final String topic, final CreatedShipment shipment, final String value) {
        await().atMost(ASYNC_TIMEOUT).untilAsserted(() -> assertThat(jdbcClient.sql("""
                        SELECT COUNT(*)
                        FROM integration_event_outbox
                        WHERE topic = :topic AND payload LIKE :trackingNumber AND payload LIKE :value
                          AND published_at IS NOT NULL
                        """)
                .param("topic", topic)
                .param("trackingNumber", "%" + shipment.trackingNumber().value() + "%")
                .param("value", "%\"" + value + "\"%")
                .query(Integer.class)
                .single()).isPositive());
    }

    private void awaitConsumed(final String topic, final String group) throws Exception {
        try (Admin admin = Admin.create(Map.of(AdminClientConfig.BOOTSTRAP_SERVERS_CONFIG,
                KAFKA.getBootstrapServers()))) {
            final Map<TopicPartition, Long> published = endOffsets(admin, topic);
            await().atMost(ASYNC_TIMEOUT).untilAsserted(() -> {
                final Map<TopicPartition, OffsetAndMetadata> committed = admin.listConsumerGroupOffsets(group)
                        .partitionsToOffsetAndMetadata().get();
                assertThat(published).isNotEmpty().allSatisfy((partition, offset) -> assertThat(
                        committed.containsKey(partition) ? committed.get(partition).offset() : 0L)
                        .isGreaterThanOrEqualTo(offset));
            });
        }
    }

    private Map<TopicPartition, Long> endOffsets(final Admin admin, final String topic) throws Exception {
        final Map<TopicPartition, OffsetSpec> latest = admin.describeTopics(List.of(topic))
                .allTopicNames().get().get(topic).partitions().stream()
                .collect(Collectors.toMap(partition -> new TopicPartition(topic, partition.partition()),
                        partition -> OffsetSpec.latest()));
        return admin.listOffsets(latest).all().get().entrySet().stream()
                .collect(Collectors.toMap(Map.Entry::getKey, entry -> endOffset(entry.getValue())));
    }

    private long endOffset(final ListOffsetsResult.ListOffsetsResultInfo offset) {
        return offset.offset();
    }

    private void notifySenderOnException(final boolean enabled) {
        final HttpResponse<String> response = superAdmin.put("/tenant-configurations/shipment/notifications", """
                {"notifyRecipientOnCreated": true, "notifyRecipientOnDispatched": true,
                 "notifyRecipientOnDelivered": true, "notifySenderOnException": %s, "notificationChannel": "SMS"}
                """.formatted(enabled));
        assertThat(response.statusCode()).as(response.body()).isEqualTo(200);
    }

    private CreatedShipment createSentShipment() {
        final HttpResponse<String> created = superAdmin.post("/shipments", E2ERequests.shipment("Wyjatek"));
        assertThat(created.statusCode()).as(created.body()).isEqualTo(200);
        final TrackingNumber trackingNumber = new TrackingNumber(
                superAdmin.json(created).get("trackingNumber").asString());
        final ShipmentId shipmentId = new ShipmentId(jdbcClient
                .sql("""
                        UPDATE shipment SET status = 'SENT' WHERE tracking_number = :trackingNumber
                        RETURNING shipment_id
                        """)
                .param("trackingNumber", trackingNumber.value())
                .query(Long.class)
                .single());
        return new CreatedShipment(shipmentId, trackingNumber);
    }

    private String reportIncident(final CreatedShipment shipment, final String category) {
        final HttpResponse<String> response = superAdmin.post("/incidents", """
                {"shipmentId": {"value": %d}, "trackingNumber": "%s", "category": "%s", "severity": "MEDIUM",
                 "description": "E2E"}
                """.formatted(shipment.shipmentId().getValue(), shipment.trackingNumber().value(), category));
        assertThat(response.statusCode()).as(response.body()).isEqualTo(201);
        final JsonNode incidentId = superAdmin.json(response);
        return incidentId.path("value").asString();
    }

    private void resolveIncident(final String incidentId, final String resolution) {
        final HttpResponse<String> response = superAdmin.post("/incidents/" + incidentId + "/resolve", """
                {"resolution": "%s", "note": "E2E"}
                """.formatted(resolution));
        assertThat(response.statusCode()).as(response.body()).isEqualTo(204);
    }

    private String statusOf(final CreatedShipment shipment) {
        return jdbcClient.sql("SELECT status FROM shipment WHERE shipment_id = :shipmentId")
                .param("shipmentId", shipment.shipmentId().getValue())
                .query(String.class)
                .single();
    }

    private record CreatedShipment(ShipmentId shipmentId, TrackingNumber trackingNumber) {
    }
}
