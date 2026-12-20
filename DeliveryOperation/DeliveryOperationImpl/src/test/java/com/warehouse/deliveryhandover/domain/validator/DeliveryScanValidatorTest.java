package com.warehouse.deliveryhandover.domain.validator;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.ValueSource;

import com.warehouse.commonassets.identificator.ProcessId;
import com.warehouse.commonassets.identificator.TrackingNumber;
import com.warehouse.deliveryhandover.domain.enumeration.HandoverFailureReason;
import com.warehouse.deliveryhandover.domain.enumeration.HandoverType;
import com.warehouse.deliveryhandover.domain.model.DeliveryHandover;
import com.warehouse.deliveryhandover.domain.vo.HandoverRequirements;
import com.warehouse.deliveryhandover.domain.vo.ReceiverPolicy;
import com.warehouse.deliveryhandover.domain.vo.HandoverShipment;
import com.warehouse.deliveryhandover.domain.vo.RecipientConfirmation;

class DeliveryScanValidatorTest {

    private static final HandoverShipment MANUAL = shipment("TRK-001", HandoverType.MANUAL);

    private static final HandoverShipment SCANNED = shipment("TRK-002", HandoverType.SCANNED);

    private static final HandoverShipment UNKNOWN = shipment("TRK-003", HandoverType.UNKNOWN);

    private final DeliveryScanValidator validator = new DeliveryScanValidator();

    @ParameterizedTest
    @ValueSource(booleans = {true, false})
    void shouldRequireScanOfManualShipment(final boolean skipInvalidShipments) {
        assertThat(validator.validate(MANUAL, handover(MANUAL), scanRequired(skipInvalidShipments)))
                .contains(HandoverFailureReason.SCAN_REQUIRED);
    }

    @ParameterizedTest
    @EnumSource(value = HandoverType.class, names = "MANUAL", mode = EnumSource.Mode.EXCLUDE)
    void shouldAcceptShipmentThatWasNotEnteredManually(final HandoverType handoverType) {
        final HandoverShipment shipment = shipment("TRK-004", handoverType);

        assertThat(validator.validate(shipment, handover(shipment), scanRequired(false))).isEmpty();
    }

    @Test
    void shouldRejectOtherShipmentsWithManualOneWhenInvalidShipmentsAreNotSkipped() {
        final DeliveryHandover handover = handover(SCANNED, UNKNOWN, MANUAL);

        assertThat(validator.validate(SCANNED, handover, scanRequired(false)))
                .contains(HandoverFailureReason.REQUEST_REJECTED);
        assertThat(validator.validate(UNKNOWN, handover, scanRequired(false)))
                .contains(HandoverFailureReason.REQUEST_REJECTED);
    }

    @Test
    void shouldAcceptOtherShipmentsWhenInvalidShipmentsAreSkipped() {
        assertThat(validator.validate(SCANNED, handover(SCANNED, MANUAL), scanRequired(true))).isEmpty();
    }

    @ParameterizedTest
    @ValueSource(booleans = {true, false})
    void shouldAcceptManualShipmentWhenScanIsNotRequired(final boolean skipInvalidShipments) {
        final HandoverRequirements requirements = new HandoverRequirements(false, ReceiverPolicy.none(), false, skipInvalidShipments,
                false);

        assertThat(validator.validate(MANUAL, handover(MANUAL, SCANNED), requirements)).isEmpty();
        assertThat(validator.validate(SCANNED, handover(MANUAL, SCANNED), requirements)).isEmpty();
    }

    @Test
    void shouldAcceptManualShipmentWhenHandoverWasSignedOffline() {
        final DeliveryHandover handover = new DeliveryHandover(new ProcessId(UUID.randomUUID()),
                List.of(MANUAL, SCANNED), new RecipientConfirmation("Jan Kowalski", "<svg/>", null, null), true);

        assertThat(validator.validate(MANUAL, handover, scanRequired(false))).isEmpty();
        assertThat(validator.validate(SCANNED, handover, scanRequired(false))).isEmpty();
    }

    @Test
    void shouldRequireScanWhenOfflineHandoverIsNotSigned() {
        final DeliveryHandover handover = new DeliveryHandover(new ProcessId(UUID.randomUUID()),
                List.of(MANUAL), new RecipientConfirmation(null, null, null, null), true);

        assertThat(validator.validate(MANUAL, handover, scanRequired(false)))
                .contains(HandoverFailureReason.SCAN_REQUIRED);
    }

    private static HandoverShipment shipment(final String trackingNumber, final HandoverType handoverType) {
        return new HandoverShipment(new TrackingNumber(trackingNumber), null, handoverType);
    }

    private HandoverRequirements scanRequired(final boolean skipInvalidShipments) {
        return new HandoverRequirements(false, ReceiverPolicy.none(), true, skipInvalidShipments, false);
    }

    private DeliveryHandover handover(final HandoverShipment... shipments) {
        return new DeliveryHandover(new ProcessId(UUID.randomUUID()), List.of(shipments),
                new RecipientConfirmation(null, null, null, null), false);
    }
}
