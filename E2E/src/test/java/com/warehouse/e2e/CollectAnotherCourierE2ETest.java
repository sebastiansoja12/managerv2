package com.warehouse.e2e;

import static com.warehouse.e2e.LogisticsE2EFixture.TERMINAL_DEVICE_SEED;
import static com.warehouse.e2e.LogisticsE2EFixture.collectDetail;
import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;

import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import javax.sql.DataSource;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.springframework.boot.test.web.server.LocalServerPort;

import com.warehouse.commonassets.context.TenantContext;
import com.warehouse.commonassets.identificator.DeliveryId;
import com.warehouse.commonassets.identificator.SupplierId;
import com.warehouse.commonassets.identificator.TenantId;
import com.warehouse.commonassets.identificator.TrackingNumber;
import com.warehouse.logisticsdelivery.application.port.primary.DeliveryPort;
import com.warehouse.logisticsdelivery.domain.vo.DeliverySnapshot;

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class CollectAnotherCourierE2ETest extends AbstractE2ETest {

    private static final Duration ASYNC_TIMEOUT = Duration.ofSeconds(30);

    private static final TenantId TENANT_ID = new TenantId(1L);

    private static final String COLLECTING_COURIER = "0071";

    private static final long COLLECTING_COURIER_ID = 930071L;

    private static final String COURIER_WITHOUT_CONSENT = "0072";

    private static final long COURIER_WITHOUT_CONSENT_ID = 930072L;

    private static final long CONSENTING_COURIER_ID = 930073L;

    private static final String WAREHOUSE_WORKER = "0074";

    private final DeliveryPort deliveryPort;

    private final TenantContext tenantContext;

    CollectAnotherCourierE2ETest(@LocalServerPort final int serverPort, final DataSource dataSource,
                                 final DeliveryPort deliveryPort, final TenantContext tenantContext) {
        super(serverPort, dataSource);
        this.deliveryPort = deliveryPort;
        this.tenantContext = tenantContext;
    }

    @BeforeAll
    void seed() {
        executeSqlScript(TERMINAL_DEVICE_SEED);
        executeSqlScript("sql/collect-another-courier-seed.sql");
    }

    @Test
    void shouldCollectShipmentOfAnotherCourierAndListItUntilDepartmentAcceptance() {
        final TrackingNumber trackingNumber = new TrackingNumber("E2E-COLLECT-OTHER-0701");
        final DeliveryId deliveryId = new DeliveryId("e2e-collect-other-0701");

        final TerminalSoapClient.SoapResponse response = collect(COLLECTING_COURIER, trackingNumber);

        assertThat(response.text("CollectResponse/Success")).isEqualTo("true");
        assertThat(shipmentStatus(trackingNumber)).isEqualTo("COLLECTED");
        assertThat(delivery(deliveryId)).containsEntry("supplier_id", CONSENTING_COURIER_ID)
                .containsEntry("collected_by_supplier_id", COLLECTING_COURIER_ID);
        assertThat(collectedBy(COLLECTING_COURIER_ID)).contains(deliveryId);
        await().atMost(ASYNC_TIMEOUT).untilAsserted(() -> assertThat(collectingCouriersInHistory(deliveryId))
                .contains(COLLECTING_COURIER_ID));

        final TerminalSoapClient.SoapResponse accepted = terminalSoapClient.sendAcceptRequest(
                LogisticsE2EFixture.departmentAcceptRequest(WAREHOUSE_WORKER, trackingNumber));

        assertThat(shipmentStatus(trackingNumber)).as("SOAP response: %s", accepted.body()).isEqualTo("ACCEPTED");
        await().atMost(ASYNC_TIMEOUT).untilAsserted(() -> assertThat(collectedBy(COLLECTING_COURIER_ID))
                .doesNotContain(deliveryId));
        assertThat(delivery(deliveryId)).containsEntry("supplier_id", CONSENTING_COURIER_ID)
                .containsEntry("collected_by_supplier_id", COLLECTING_COURIER_ID);
    }

    @Test
    void shouldRejectShipmentWhenAssignedCourierDidNotConsent() {
        assertCollectionRejected(new TrackingNumber("E2E-COLLECT-OTHER-0702"),
                new DeliveryId("e2e-collect-other-0702"));
    }

    @Test
    void shouldRejectShipmentWhenTenantDoesNotAllowCollectingForOtherCouriers() {
        allowCollectingInTenant(false);
        try {
            assertCollectionRejected(new TrackingNumber("E2E-COLLECT-OTHER-0704"),
                    new DeliveryId("e2e-collect-other-0704"));
        } finally {
            allowCollectingInTenant(true);
        }
    }

    @AfterAll
    void restoreTenantSetting() {
        allowCollectingInTenant(false);
    }

    @Test
    void shouldAssignCollectingCourierToShipmentWithoutCourier() {
        final TrackingNumber trackingNumber = new TrackingNumber("E2E-COLLECT-OTHER-0703");

        final TerminalSoapClient.SoapResponse response = collect(COURIER_WITHOUT_CONSENT, trackingNumber);

        assertThat(response.text("CollectResponse/Success")).isEqualTo("true");
        assertThat(delivery(new DeliveryId("e2e-collect-other-0703")))
                .containsEntry("supplier_id", COURIER_WITHOUT_CONSENT_ID)
                .containsEntry("collected_by_supplier_id", COURIER_WITHOUT_CONSENT_ID);
    }

    private void assertCollectionRejected(final TrackingNumber trackingNumber, final DeliveryId deliveryId) {
        final Map<String, Object> deliveryBefore = delivery(deliveryId);

        final TerminalSoapClient.SoapResponse response = collect(COLLECTING_COURIER, trackingNumber);

        assertThat(response.elements("CollectResponseDetails/CollectResponseDetail")).containsExactly(
                Map.of("TrackingNumber", trackingNumber.value(), "Success", "false",
                        "ErrorCode", "ASSIGNED_TO_ANOTHER_COURIER",
                        "ErrorMessage", "Shipment is assigned to another courier"));
        assertThat(shipmentStatus(trackingNumber)).isEqualTo("CREATED");
        assertThat(delivery(deliveryId)).isEqualTo(deliveryBefore)
                .containsEntry("collected_by_supplier_id", null);
        assertRejectionLogged(UUID.fromString(response.text("CollectResponse/ProcessId")), trackingNumber);
    }

    private void allowCollectingInTenant(final boolean allowed) {
        jdbcClient.sql("""
                        UPDATE tenant_configurations
                        SET allow_collect_another_courier_shipment = :allowed
                        WHERE tenant_id = :tenantId
                        """)
                .param("allowed", allowed)
                .param("tenantId", TENANT_ID.value())
                .update();
    }

    private TerminalSoapClient.SoapResponse collect(final String courierNumber, final TrackingNumber trackingNumber) {
        final TerminalSoapClient.SoapResponse response = terminalSoapClient.sendCollectRequest(
                LogisticsE2EFixture.courierCollectRequest(courierNumber, collectDetail(trackingNumber, "SCANNED")));
        assertThat(response.statusCode()).as("SOAP response: %s", response.body()).isEqualTo(200);
        return response;
    }

    private List<DeliveryId> collectedBy(final long supplierId) {
        return tenantContext.runAs(TENANT_ID, () -> deliveryPort.findDeliveriesCollectedBy(
                        new SupplierId(supplierId), 0, 25)).stream()
                .map(DeliverySnapshot::deliveryId)
                .toList();
    }

    private String shipmentStatus(final TrackingNumber trackingNumber) {
        return jdbcClient.sql("SELECT status FROM shipment WHERE tracking_number = :trackingNumber")
                .param("trackingNumber", trackingNumber.value())
                .query(String.class)
                .single();
    }

    private Map<String, Object> delivery(final DeliveryId deliveryId) {
        return jdbcClient.sql("SELECT supplier_id, collected_by_supplier_id, version FROM delivery WHERE id = :id")
                .param("id", deliveryId.getId())
                .query()
                .singleRow();
    }

    private List<Long> collectingCouriersInHistory(final DeliveryId deliveryId) {
        return jdbcClient.sql("""
                        SELECT collected_by_supplier_id
                        FROM delivery_history
                        WHERE delivery_id = :id
                          AND collected_by_supplier_id IS NOT NULL
                        """)
                .param("id", deliveryId.getId())
                .query(Long.class)
                .list();
    }

    private void assertRejectionLogged(final UUID processId, final TrackingNumber trackingNumber) {
        await().atMost(ASYNC_TIMEOUT).untilAsserted(() -> assertThat(jdbcClient.sql("""
                        SELECT fault_description
                        FROM communication_log_details
                        WHERE process_id = :processId
                          AND source_service = 'LOGISTICS_ORCHESTRATOR'
                          AND target_service = 'LOGISTICS_ORCHESTRATOR'
                          AND request LIKE :trackingNumber
                        """)
                .param("processId", processId)
                .param("trackingNumber", "%" + trackingNumber.value() + "%")
                .query(String.class)
                .list()).containsExactly("Shipment is assigned to another courier"));
    }
}
