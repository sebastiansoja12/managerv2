package com.warehouse.e2e;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.core.io.ClassPathResource;

import com.warehouse.commonassets.identificator.DepartmentCode;
import com.warehouse.commonassets.identificator.DepartmentId;
import com.warehouse.commonassets.identificator.DeviceId;
import com.warehouse.commonassets.identificator.ShipmentId;
import com.warehouse.commonassets.identificator.SupplierCode;
import com.warehouse.commonassets.identificator.TrackingNumber;
import com.warehouse.commonassets.identificator.UserId;

public final class LogisticsE2EFixture {

    public static final String TERMINAL_DEVICE_SEED = "sql/terminal-device-seed.sql";

    public static final String DELIVERY_REJECT_SEED = "sql/delivery-reject-seed.sql";

    public static final DepartmentId DEPARTMENT_ID = new DepartmentId(1L);

    public static final DepartmentCode DEPARTMENT_CODE = new DepartmentCode("KT1");

    public static final UserId TERMINAL_USER_ID = new UserId(1001L);

    public static final String TERMINAL_USERNAME = "e2e.terminal@manager.local";

    public static final DeviceId TERMINAL_DEVICE_ID = new DeviceId("TL:e2e-terminal-0001");

    public static final String TERMINAL_PAIR_KEY = "e2e-terminal-0001-pair-key";

    public static final String TERMINAL_VERSION = "1.0.0";

    public static final String WAREHOUSE_TERMINAL_SEED = "sql/warehouse-terminal-seed.sql";

    public static final DeviceId WAREHOUSE_DEVICE_ID = new DeviceId("TL:e2e-warehouse-0001");

    public static final String WAREHOUSE_USERNAME = "e2e.warehouse@manager.local";

    public static final String WAREHOUSE_PAIR_KEY = "e2e-warehouse-0001-pair-key";

    public static final SupplierCode SUPPLIER_CODE = new SupplierCode("e2eSupplier");

    public static final ShipmentId REJECTED_SHIPMENT_ID = new ShipmentId(900000001L);

    public static final TrackingNumber REJECTED_SHIPMENT_TRACKING_NUMBER = new TrackingNumber("E2E-REJECT-0001");

    public static final String REJECTED_DELIVERY_ID = "e2e-reject-delivery-0001";

    public static final String REJECT_REASON = "Recipient refused to accept the parcel";

    public static final String PICKUP_SCAN_SEED = "sql/pickup-scan-seed.sql";

    public static final String DELIVERY_SCAN_SEED = "sql/delivery-scan-seed.sql";

    public static final String HANDOVER_PLACE_SEED = "sql/handover-place-seed.sql";

    public static final String COLLECT_SEED = "sql/collect-seed.sql";

    public static final ShipmentId CREATED_SHIPMENT_ID = new ShipmentId(900000101L);

    public static final TrackingNumber CREATED_SHIPMENT_TRACKING_NUMBER = new TrackingNumber("E2E-COLLECT-0101");

    public static final ShipmentId PREPARED_SHIPMENT_ID = new ShipmentId(900000102L);

    public static final TrackingNumber PREPARED_SHIPMENT_TRACKING_NUMBER = new TrackingNumber("E2E-COLLECT-0102");

    public static final ShipmentId PARTIALLY_COLLECTED_SHIPMENT_ID = new ShipmentId(900000103L);

    public static final TrackingNumber PARTIALLY_COLLECTED_SHIPMENT_TRACKING_NUMBER = new TrackingNumber("E2E-COLLECT-0103");

    public static final ShipmentId SENT_SHIPMENT_ID = new ShipmentId(900000104L);

    public static final TrackingNumber SENT_SHIPMENT_TRACKING_NUMBER = new TrackingNumber("E2E-COLLECT-0104");

    public static final TrackingNumber UNKNOWN_TRACKING_NUMBER = new TrackingNumber("E2E-COLLECT-UNKNOWN");

    public static final String DELIVERY_RETURN_SEED = "sql/delivery-return-seed.sql";

    public static final TrackingNumber WRONG_TOKEN_RETURN_SHIPMENT_TRACKING_NUMBER = new TrackingNumber("E2E-RETURN-0212");

    public static final String WRONG_TOKEN_DELIVERY_ID = "e2e-return-delivery-0202";

    public static final String VALID_RETURN_TOKEN = "12345";

    public static final ShipmentId RETURNED_SHIPMENT_ID = new ShipmentId(900000201L);

    public static final ShipmentId RETURN_SHIPMENT_ID = new ShipmentId(900000211L);

    public static final TrackingNumber RETURN_SHIPMENT_TRACKING_NUMBER = new TrackingNumber("E2E-RETURN-0211");

    public static final String RETURNED_DELIVERY_ID = "e2e-return-delivery-0201";

    public static final String DELIVERY_MISSED_SEED = "sql/delivery-missed-seed.sql";

    public static final TrackingNumber MISSED_SHIPMENT_TRACKING_NUMBER = new TrackingNumber("E2E-MISSED-0203");

    public static final TrackingNumber UNKNOWN_TERMINAL_TRACKING_NUMBER = new TrackingNumber("E2E-TERMINAL-UNKNOWN");

    private LogisticsE2EFixture() {
    }

    public static String collectRequest(final List<TrackingNumber> trackingNumbers) {
        final String collectDetails = trackingNumbers.stream()
                .map(trackingNumber -> "<CollectDetail><TrackingNumber>" + trackingNumber.value()
                        + "</TrackingNumber></CollectDetail>")
                .collect(Collectors.joining());
        return fillTemplate("soap/collect-request.xml", Map.of(
                "version", TERMINAL_VERSION,
                "deviceId", TERMINAL_DEVICE_ID.value(),
                "username", TERMINAL_USERNAME,
                "departmentCode", DEPARTMENT_CODE.value(),
                "pairKey", TERMINAL_PAIR_KEY,
                "collectDetails", collectDetails));
    }

    public static String courierCollectRequest(final String courierNumber, final String collectDetails) {
        return fillTemplate("soap/collect-request.xml", Map.of(
                "version", TERMINAL_VERSION,
                "deviceId", "TL:e2e-courier-" + courierNumber,
                "username", "e2e.courier." + courierNumber + "@manager.local",
                "departmentCode", DEPARTMENT_CODE.value(),
                "pairKey", "e2e-courier-" + courierNumber + "-pair-key",
                "collectDetails", collectDetails));
    }

    public static String collectDetail(final TrackingNumber trackingNumber, final String identificationMethod) {
        return "<CollectDetail><TrackingNumber>" + trackingNumber.value() + "</TrackingNumber><IdentificationMethod>"
                + identificationMethod + "</IdentificationMethod></CollectDetail>";
    }

    public static String collectDetail(final TrackingNumber trackingNumber) {
        return "<CollectDetail><TrackingNumber>" + trackingNumber.value() + "</TrackingNumber></CollectDetail>";
    }

    public static String signedHandoverRequest(final String courierNumber, final String handoverDetails) {
        return handoverRequest(courierNumber,
                "<RecipientName>Anna Odbiorca</RecipientName><Signature>e2e-recipient-signature</Signature>",
                handoverDetails);
    }

    public static String handoverRequestAt(final String handoverPlace, final String handoverNote,
                                           final String courierNumber, final boolean signed,
                                           final String handoverDetails) {
        final String confirmation = signed
                ? "<RecipientName>Ewa Sąsiadka</RecipientName><Signature>e2e-neighbour-signature</Signature>"
                : "";
        final String note = handoverNote == null ? "" : "<HandoverNote>" + handoverNote + "</HandoverNote>";
        return handoverRequest(courierNumber,
                confirmation + "<HandoverPlace>" + handoverPlace + "</HandoverPlace>" + note, handoverDetails);
    }

    public static String unsignedHandoverRequest(final String courierNumber, final String handoverDetails) {
        return handoverRequest(courierNumber, "", handoverDetails);
    }

    private static String handoverRequest(final String courierNumber, final String recipientConfirmation,
                                          final String handoverDetails) {
        return fillTemplate("soap/handover-request.xml", Map.of(
                "version", TERMINAL_VERSION,
                "deviceId", "TL:e2e-courier-" + courierNumber,
                "username", "e2e.courier." + courierNumber + "@manager.local",
                "departmentCode", DEPARTMENT_CODE.value(),
                "pairKey", "e2e-courier-" + courierNumber + "-pair-key",
                "recipientConfirmation", recipientConfirmation,
                "handoverDetails", handoverDetails));
    }

    public static String handoverDetail(final TrackingNumber trackingNumber, final String identificationMethod) {
        return "<HandoverDetail><TrackingNumber>" + trackingNumber.value() + "</TrackingNumber><IdentificationMethod>"
                + identificationMethod + "</IdentificationMethod></HandoverDetail>";
    }

    public static String handoverDetail(final TrackingNumber trackingNumber) {
        return "<HandoverDetail><TrackingNumber>" + trackingNumber.value() + "</TrackingNumber></HandoverDetail>";
    }

    public static String deliveryRejectRequest() {
        return fillTemplate("soap/delivery-reject-request.xml", Map.of(
                "version", TERMINAL_VERSION,
                "deviceId", TERMINAL_DEVICE_ID.value(),
                "username", TERMINAL_USERNAME,
                "departmentCode", DEPARTMENT_CODE.value(),
                "deviceUserType", "SUPPLIER",
                "pairKey", TERMINAL_PAIR_KEY,
                "trackingNumber", REJECTED_SHIPMENT_TRACKING_NUMBER.value(),
                "supplierCode", SUPPLIER_CODE.value(),
                "rejectReason", REJECT_REASON));
    }

    public static String deliveryReturnRequest(final TrackingNumber trackingNumber, final String returnToken) {
        return fillTemplate("soap/delivery-return-request.xml", Map.of(
                "version", TERMINAL_VERSION,
                "deviceId", TERMINAL_DEVICE_ID.value(),
                "username", TERMINAL_USERNAME,
                "departmentCode", DEPARTMENT_CODE.value(),
                "pairKey", TERMINAL_PAIR_KEY,
                "trackingNumber", trackingNumber.value(),
                "supplierCode", SUPPLIER_CODE.value(),
                "returnToken", returnToken));
    }

    public static String deliveryMissedRequest(final TrackingNumber trackingNumber) {
        return deliveryMissedRequest(TERMINAL_DEVICE_ID.value(), TERMINAL_USERNAME, TERMINAL_PAIR_KEY, trackingNumber);
    }

    public static String courierMissedRequest(final String courierNumber, final TrackingNumber trackingNumber) {
        return deliveryMissedRequest("TL:e2e-courier-" + courierNumber,
                "e2e.courier." + courierNumber + "@manager.local",
                "e2e-courier-" + courierNumber + "-pair-key", trackingNumber);
    }

    private static String deliveryMissedRequest(final String deviceId, final String username, final String pairKey,
                                                final TrackingNumber trackingNumber) {
        return fillTemplate("soap/delivery-missed-request.xml", Map.of(
                "version", TERMINAL_VERSION,
                "deviceId", deviceId,
                "username", username,
                "departmentCode", DEPARTMENT_CODE.value(),
                "pairKey", pairKey,
                "trackingNumber", trackingNumber.value(),
                "supplierCode", SUPPLIER_CODE.value()));
    }

    public static String outForDeliveryRequest(final String courierNumber, final List<TrackingNumber> trackingNumbers) {
        final String outForDeliveryDetails = trackingNumbers.stream()
                .map(trackingNumber -> "<OutForDeliveryDetail><TrackingNumber>" + trackingNumber.value()
                        + "</TrackingNumber></OutForDeliveryDetail>")
                .collect(Collectors.joining());
        return fillTemplate("soap/out-for-delivery-request.xml", Map.of(
                "version", TERMINAL_VERSION,
                "deviceId", "TL:e2e-courier-" + courierNumber,
                "username", "e2e.courier." + courierNumber + "@manager.local",
                "departmentCode", DEPARTMENT_CODE.value(),
                "pairKey", "e2e-courier-" + courierNumber + "-pair-key",
                "outForDeliveryDetails", outForDeliveryDetails));
    }

    public static String deliveryRejectRequest(final TrackingNumber trackingNumber) {
        return fillTemplate("soap/delivery-reject-request.xml", Map.of(
                "version", TERMINAL_VERSION,
                "deviceId", TERMINAL_DEVICE_ID.value(),
                "username", TERMINAL_USERNAME,
                "departmentCode", DEPARTMENT_CODE.value(),
                "deviceUserType", "SUPPLIER",
                "pairKey", TERMINAL_PAIR_KEY,
                "trackingNumber", trackingNumber.value(),
                "supplierCode", SUPPLIER_CODE.value(),
                "rejectReason", REJECT_REASON));
    }

    public static String warehouseRejectRequest(final TrackingNumber trackingNumber) {
        return fillTemplate("soap/delivery-reject-request.xml", Map.of(
                "version", TERMINAL_VERSION,
                "deviceId", WAREHOUSE_DEVICE_ID.value(),
                "username", WAREHOUSE_USERNAME,
                "departmentCode", DEPARTMENT_CODE.value(),
                "deviceUserType", "SUPPLIER",
                "pairKey", WAREHOUSE_PAIR_KEY,
                "trackingNumber", trackingNumber.value(),
                "supplierCode", SUPPLIER_CODE.value(),
                "rejectReason", REJECT_REASON));
    }

    public static String warehouseAcceptRequest(final TrackingNumber trackingNumber) {
        return acceptRequest(WAREHOUSE_DEVICE_ID.value(), WAREHOUSE_USERNAME, WAREHOUSE_PAIR_KEY, trackingNumber);
    }

    public static String departmentAcceptRequest(final String workerNumber, final TrackingNumber trackingNumber) {
        return acceptRequest("TL:e2e-warehouse-" + workerNumber,
                "e2e.warehouse." + workerNumber + "@manager.local",
                "e2e-warehouse-" + workerNumber + "-pair-key", trackingNumber);
    }

    private static String acceptRequest(final String deviceId, final String username, final String pairKey,
                                        final TrackingNumber trackingNumber) {
        return fillTemplate("soap/accept-request.xml", Map.of(
                "version", TERMINAL_VERSION,
                "deviceId", deviceId,
                "username", username,
                "departmentCode", DEPARTMENT_CODE.value(),
                "deviceUserType", "WAREHOUSE",
                "pairKey", pairKey,
                "trackingNumber", trackingNumber.value()));
    }

    private static String fillTemplate(final String templatePath, final Map<String, String> values) {
        String content = readResource(templatePath);
        for (final Map.Entry<String, String> value : values.entrySet()) {
            content = content.replace("${" + value.getKey() + "}", value.getValue());
        }
        return content;
    }

    private static String readResource(final String path) {
        try {
            return new ClassPathResource(path).getContentAsString(StandardCharsets.UTF_8);
        } catch (final IOException exception) {
            throw new UncheckedIOException(exception);
        }
    }
}
