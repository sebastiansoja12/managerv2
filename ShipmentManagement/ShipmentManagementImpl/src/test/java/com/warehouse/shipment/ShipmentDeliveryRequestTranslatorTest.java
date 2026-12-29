package com.warehouse.shipment;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;

import com.warehouse.commonassets.enumeration.ShipmentStatus;
import com.warehouse.commonassets.enumeration.delivery.DeliveryCancelReason;
import com.warehouse.commonassets.enumeration.delivery.DeliveryDerivationType;
import com.warehouse.commonassets.enumeration.delivery.DeliveryTargetType;
import com.warehouse.commonassets.identificator.DepartmentId;
import com.warehouse.commonassets.identificator.PickupPointId;
import com.warehouse.commonassets.identificator.ShipmentId;
import com.warehouse.delivery.api.dto.DeliveryRouteDto;
import com.warehouse.delivery.api.dto.DeliveryTargetDto;
import com.warehouse.delivery.api.event.DeliveryCancellationRequestedIntegrationEvent;
import com.warehouse.delivery.api.event.DeliveryCreationRequestedIntegrationEvent;
import com.warehouse.delivery.api.event.DeliveryDerivationRequestedIntegrationEvent;
import com.warehouse.delivery.api.event.DeliveryDestinationChangeRequestedIntegrationEvent;
import com.warehouse.eventoutbox.integration.model.IntegrationEvent;
import com.warehouse.eventoutbox.publication.IntegrationEventTranslationRegistry;
import com.warehouse.shipment.application.listener.ShipmentDeliveryRequestTranslator;
import com.warehouse.shipment.domain.enumeration.DeliveryMethod;
import com.warehouse.shipment.domain.enumeration.PickupMethod;
import com.warehouse.shipment.domain.enumeration.ShipmentDerivationType;
import com.warehouse.shipment.domain.event.ShipmentCanceled;
import com.warehouse.shipment.domain.event.ShipmentCreated;
import com.warehouse.shipment.domain.event.ShipmentDestinationChanged;
import com.warehouse.shipment.domain.event.ShipmentEvent;
import com.warehouse.shipment.domain.event.ShipmentStatusChanged;
import com.warehouse.shipment.domain.model.ShipmentFixture;
import com.warehouse.shipment.domain.vo.ShipmentDeliveryPlan;
import com.warehouse.shipment.domain.vo.ShipmentDerivation;
import com.warehouse.shipment.domain.vo.ShipmentSnapshot;

class ShipmentDeliveryRequestTranslatorTest {

    private static final DepartmentId ORIGIN = new DepartmentId(1L);
    private static final DepartmentId DESTINATION = new DepartmentId(2L);
    private static final PickupPointId LOCKER = new PickupPointId(UUID.randomUUID());
    private static final Instant NOW = Instant.parse("2026-12-29T10:00:00Z");

    private final ShipmentSnapshot snapshot = DataTestCreator.shipment().snapshot();
    private final DeliveryTargetDto target = target(snapshot.shipmentId());
    private final IntegrationEventTranslationRegistry registry = new IntegrationEventTranslationRegistry();

    ShipmentDeliveryRequestTranslatorTest() {
        this.registry.postProcessAfterInitialization(new ShipmentDeliveryRequestTranslator(), "translator");
    }

    @Test
    void shouldRequestDeliveryWithPlannedRoute() {
        final DeliveryCreationRequestedIntegrationEvent request = translate(new ShipmentCreated(snapshot,
                new ShipmentDeliveryPlan(ORIGIN, DESTINATION, PickupMethod.DEPARTMENT, DeliveryMethod.LOCKER, null,
                        LOCKER), NOW), DeliveryCreationRequestedIntegrationEvent.class);

        assertThat(request.target()).isEqualTo(target);
        assertThat(request.route()).isEqualTo(new DeliveryRouteDto(ORIGIN,
                com.warehouse.commonassets.enumeration.delivery.PickupMethod.DEPARTMENT, null, DESTINATION,
                com.warehouse.commonassets.enumeration.delivery.DeliveryMethod.LOCKER, LOCKER));
        assertThat(request.requestedAt()).isEqualTo(NOW);
    }

    @ParameterizedTest
    @CsvSource({"RETURN, RETURN", "REDIRECT, FOLLOWING", "SPLIT, FOLLOWING"})
    void shouldRequestDeliveryDerivedFromSourceShipment(final ShipmentDerivationType shipmentDerivation,
                                                        final DeliveryDerivationType deliveryDerivation) {
        final DeliveryDerivationRequestedIntegrationEvent request = translate(new ShipmentCreated(snapshot,
                new ShipmentDerivation(new ShipmentId(7L), shipmentDerivation, DESTINATION), NOW),
                DeliveryDerivationRequestedIntegrationEvent.class);

        assertThat(request.target()).isEqualTo(target);
        assertThat(request.source()).isEqualTo(target(new ShipmentId(7L)));
        assertThat(request.derivationType()).isEqualTo(deliveryDerivation);
        assertThat(request.destinationDepartmentId()).isEqualTo(DESTINATION);
    }

    @Test
    void shouldRequestDestinationChangeOnlyWhenDepartmentIsKnown() {
        assertThat(translate(new ShipmentDestinationChanged(snapshot, DESTINATION, NOW),
                DeliveryDestinationChangeRequestedIntegrationEvent.class).destinationDepartmentId())
                .isEqualTo(DESTINATION);
        assertThat(registry.translate(new ShipmentDestinationChanged(snapshot, NOW))).isEmpty();
    }

    @Test
    void shouldRequestCancellationOfCanceledShipment() {
        assertThat(translate(new ShipmentCanceled(snapshot, NOW), DeliveryCancellationRequestedIntegrationEvent.class)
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

    private <T> T translate(final ShipmentEvent event, final Class<T> requestType) {
        final List<IntegrationEvent> requests = registry.translate(event);
        assertThat(requests).hasSize(1);
        return requestType.cast(requests.getFirst());
    }

    private static DeliveryTargetDto target(final ShipmentId shipmentId) {
        return new DeliveryTargetDto(DeliveryTargetType.SHIPMENT, shipmentId.getValue().toString());
    }
}
