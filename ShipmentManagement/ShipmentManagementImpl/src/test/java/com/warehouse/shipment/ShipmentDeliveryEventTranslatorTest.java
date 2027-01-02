package com.warehouse.shipment;

import com.warehouse.shipment.domain.event.ShipmentReturnCanceled;
import com.warehouse.delivery.api.event.DeliveryTargetReturnCanceledIntegrationEvent;
import static org.assertj.core.api.Assertions.assertThat;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;

import com.warehouse.commonassets.enumeration.HandoverPlace;
import com.warehouse.commonassets.enumeration.ShipmentExceptionType;
import com.warehouse.commonassets.enumeration.ShipmentStatus;
import com.warehouse.commonassets.enumeration.delivery.DeliveryAttemptResult;
import com.warehouse.commonassets.enumeration.delivery.DeliveryCancelReason;
import com.warehouse.commonassets.enumeration.delivery.DeliveryDerivationType;
import com.warehouse.commonassets.enumeration.delivery.DeliveryTargetType;
import com.warehouse.commonassets.identificator.DepartmentId;
import com.warehouse.commonassets.identificator.PickupPointId;
import com.warehouse.commonassets.identificator.ShipmentId;
import com.warehouse.commonassets.identificator.SignatureId;
import com.warehouse.commonassets.identificator.SupplierId;
import com.warehouse.commonassets.identificator.VehicleId;
import com.warehouse.delivery.api.dto.DeliveryHandoverReceiptDto;
import com.warehouse.delivery.api.dto.DeliveryRouteDto;
import com.warehouse.delivery.api.dto.DeliveryTargetDto;
import com.warehouse.delivery.api.event.DeliveryTargetAcceptedIntegrationEvent;
import com.warehouse.delivery.api.event.DeliveryTargetAttemptFailedIntegrationEvent;
import com.warehouse.delivery.api.event.DeliveryTargetDeliveredIntegrationEvent;
import com.warehouse.delivery.api.event.DeliveryTargetDerivedIntegrationEvent;
import com.warehouse.delivery.api.event.DeliveryTargetDestinationChangedIntegrationEvent;
import com.warehouse.delivery.api.event.DeliveryTargetRegisteredIntegrationEvent;
import com.warehouse.delivery.api.event.DeliveryTargetSentOutIntegrationEvent;
import com.warehouse.delivery.api.event.DeliveryTargetWithdrawnIntegrationEvent;
import com.warehouse.eventoutbox.integration.model.IntegrationEvent;
import com.warehouse.eventoutbox.publication.IntegrationEventTranslationRegistry;
import com.warehouse.shipment.application.listener.ShipmentDeliveryEventTranslator;
import com.warehouse.shipment.domain.enumeration.DeliveryMethod;
import com.warehouse.shipment.domain.enumeration.PickupMethod;
import com.warehouse.shipment.domain.enumeration.ShipmentDerivationType;
import com.warehouse.shipment.domain.event.ShipmentAcceptedInDepartment;
import com.warehouse.shipment.domain.event.ShipmentCanceled;
import com.warehouse.shipment.domain.event.ShipmentCreated;
import com.warehouse.shipment.domain.event.ShipmentDelivered;
import com.warehouse.shipment.domain.event.ShipmentDestinationChanged;
import com.warehouse.shipment.domain.event.ShipmentEvent;
import com.warehouse.shipment.domain.event.ShipmentExceptionReported;
import com.warehouse.shipment.domain.event.ShipmentHandedOver;
import com.warehouse.shipment.domain.event.ShipmentRejected;
import com.warehouse.shipment.domain.event.ShipmentSentOutForDelivery;
import com.warehouse.shipment.domain.event.ShipmentStatusChanged;
import com.warehouse.shipment.domain.model.ShipmentFixture;
import com.warehouse.shipment.domain.vo.HandoverReceipt;
import com.warehouse.shipment.domain.vo.ShipmentDeliveryPlan;
import com.warehouse.shipment.domain.vo.ShipmentDerivation;
import com.warehouse.shipment.domain.vo.ShipmentSnapshot;

class ShipmentDeliveryEventTranslatorTest {

    private static final DepartmentId ORIGIN = new DepartmentId(1L);
    private static final DepartmentId DESTINATION = new DepartmentId(2L);
    private static final PickupPointId LOCKER = new PickupPointId(UUID.randomUUID());
    private static final Instant NOW = Instant.parse("2026-12-29T10:00:00Z");

    private final ShipmentSnapshot snapshot = DataTestCreator.shipment().snapshot();
    private final DeliveryTargetDto target = target(snapshot.shipmentId());
    private final IntegrationEventTranslationRegistry registry = new IntegrationEventTranslationRegistry();

    ShipmentDeliveryEventTranslatorTest() {
        this.registry.postProcessAfterInitialization(new ShipmentDeliveryEventTranslator(), "translator");
    }

    @Test
    void shouldRequestDeliveryWithPlannedRoute() {
        final DeliveryTargetRegisteredIntegrationEvent request = translate(new ShipmentCreated(snapshot,
                new ShipmentDeliveryPlan(ORIGIN, DESTINATION, PickupMethod.DEPARTMENT, DeliveryMethod.LOCKER, null,
                        LOCKER), NOW), DeliveryTargetRegisteredIntegrationEvent.class);

        assertThat(request.target()).isEqualTo(target);
        assertThat(request.route()).isEqualTo(new DeliveryRouteDto(ORIGIN,
                com.warehouse.commonassets.enumeration.delivery.PickupMethod.DEPARTMENT, null, DESTINATION,
                com.warehouse.commonassets.enumeration.delivery.DeliveryMethod.LOCKER, LOCKER));
        assertThat(request.reportedAt()).isEqualTo(NOW);
    }

    @ParameterizedTest
    @CsvSource({"RETURN, RETURN", "REDIRECT, REDIRECT"})
    void shouldRequestDeliveryDerivedFromSourceShipment(final ShipmentDerivationType shipmentDerivation,
                                                        final DeliveryDerivationType deliveryDerivation) {
        final DeliveryTargetDerivedIntegrationEvent request = translate(new ShipmentCreated(snapshot,
                new ShipmentDerivation(new ShipmentId(7L), shipmentDerivation), NOW),
                DeliveryTargetDerivedIntegrationEvent.class);

        assertThat(request.target()).isEqualTo(target);
        assertThat(request.source()).isEqualTo(target(new ShipmentId(7L)));
        assertThat(request.derivationType()).isEqualTo(deliveryDerivation);
    }

    @Test
    void shouldRequestDestinationChange() {
        assertThat(translate(new ShipmentDestinationChanged(snapshot, DESTINATION, NOW),
                DeliveryTargetDestinationChangedIntegrationEvent.class).destinationDepartmentId())
                .isEqualTo(DESTINATION);
    }

    @Test
    void shouldRequestRestorationOfDeliveryWhenReturnIsCanceled() {
        assertThat(translate(new ShipmentReturnCanceled(snapshot, snapshot, NOW),
                DeliveryTargetReturnCanceledIntegrationEvent.class).target()).isEqualTo(target);
    }

    @Test
    void shouldRequestCancellationOfCanceledShipment() {
        assertThat(translate(new ShipmentCanceled(snapshot, NOW), DeliveryTargetWithdrawnIntegrationEvent.class)
                .reason()).isEqualTo(DeliveryCancelReason.SHIPMENT_WITHDRAWN);
    }

    @ParameterizedTest
    @EnumSource(ShipmentStatus.class)
    void shouldRequestCancellationOnlyForLostStatus(final ShipmentStatus status) {
        final ShipmentSnapshot changed = ShipmentFixture.builder()
                .shipmentId(snapshot.shipmentId())
                .shipmentStatus(status)
                .build()
                .snapshot();

        final List<IntegrationEvent> requests = registry.translate(new ShipmentStatusChanged(changed, NOW));

        assertThat(requests).hasSize(status == ShipmentStatus.LOST ? 1 : 0);
    }

    @Test
    void shouldRequestStepsOfDelivery() {
        final DeliveryTargetAcceptedIntegrationEvent acceptance = translate(new ShipmentAcceptedInDepartment(
                snapshot, snapshot, new SupplierId(4L), new VehicleId(7L), NOW),
                DeliveryTargetAcceptedIntegrationEvent.class);

        assertThat(acceptance.target()).isEqualTo(target);
        assertThat(acceptance.supplierId()).isEqualTo(new SupplierId(4L));
        assertThat(acceptance.vehicleId()).isEqualTo(new VehicleId(7L));
        assertThat(translate(new ShipmentSentOutForDelivery(snapshot, snapshot, NOW),
                DeliveryTargetSentOutIntegrationEvent.class).target()).isEqualTo(target);
    }

    @Test
    void shouldReportFailedAttemptWhenRecipientWasUnavailable() {
        final DeliveryTargetAttemptFailedIntegrationEvent request = translate(new ShipmentExceptionReported(snapshot,
                ShipmentExceptionType.DELIVERY_ATTEMPT_FAILED, NOW),
                DeliveryTargetAttemptFailedIntegrationEvent.class);

        assertThat(request.target()).isEqualTo(target);
        assertThat(request.result()).isEqualTo(DeliveryAttemptResult.RECIPIENT_UNAVAILABLE);
        assertThat(request.comment()).isNull();
        assertThat(request.reportedAt()).isEqualTo(NOW);
    }

    @Test
    void shouldReportRejectedAttemptWithReason() {
        final DeliveryTargetAttemptFailedIntegrationEvent request = translate(
                new ShipmentRejected(snapshot, "Damaged", NOW), DeliveryTargetAttemptFailedIntegrationEvent.class);

        assertThat(request.target()).isEqualTo(target);
        assertThat(request.result()).isEqualTo(DeliveryAttemptResult.REJECTED);
        assertThat(request.comment()).isEqualTo("Damaged");
    }

    @Test
    void shouldRequestCompletionWithSignatureAndReceiptWhenShipmentIsHandedOver() {
        final DeliveryTargetDeliveredIntegrationEvent request = translate(new ShipmentHandedOver(snapshot,
                snapshot, new SignatureId(55L), new HandoverReceipt(HandoverPlace.NEIGHBOUR, "Jan", "note"), NOW),
                DeliveryTargetDeliveredIntegrationEvent.class);

        assertThat(request.target()).isEqualTo(target);
        assertThat(request.signatureId()).isEqualTo(new SignatureId(55L));
        assertThat(request.handoverReceipt())
                .isEqualTo(new DeliveryHandoverReceiptDto(HandoverPlace.NEIGHBOUR, "Jan", "note"));
    }

    @Test
    void shouldRequestCompletionWhenShipmentIsDeliveredWithoutHandover() {
        final DeliveryTargetDeliveredIntegrationEvent request = translate(new ShipmentDelivered(snapshot, NOW),
                DeliveryTargetDeliveredIntegrationEvent.class);

        assertThat(request.signatureId()).isNull();
        assertThat(request.handoverReceipt()).isNull();
    }

    private <T> T translate(final ShipmentEvent event, final Class<T> requestType) {
        final List<IntegrationEvent> requests = registry.translate(event);
        assertThat(requests).hasSize(1);
        return requestType.cast(requests.getFirst());
    }

    private static DeliveryTargetDto target(final ShipmentId shipmentId) {
        return new DeliveryTargetDto(DeliveryTargetType.SHIPMENT, shipmentId.getValue().toString());
    }
}
