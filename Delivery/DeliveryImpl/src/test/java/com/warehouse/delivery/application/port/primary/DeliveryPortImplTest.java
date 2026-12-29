package com.warehouse.delivery.application.port.primary;

import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.ParameterizedTest;
import com.warehouse.commonassets.enumeration.delivery.DeliveryDerivationType;
import com.warehouse.delivery.domain.vo.DeliveryRelation;
import com.warehouse.delivery.domain.enumeration.DeliveryRelationType;
import com.warehouse.delivery.application.port.secondary.DeliveryRelationRepository;
import com.warehouse.delivery.application.service.DeliveryRelationService;
import java.time.Instant;
import static com.warehouse.delivery.domain.model.DeliveryFixture.*;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.time.Clock;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.InOrder;

import com.warehouse.commonassets.enumeration.delivery.DeliveryAttemptResult;
import com.warehouse.commonassets.enumeration.delivery.DeliveryCancelReason;
import com.warehouse.commonassets.enumeration.delivery.DeliveryStatus;
import com.warehouse.commonassets.identificator.DeliveryId;
import com.warehouse.commonassets.identificator.DepartmentId;
import com.warehouse.commonassets.identificator.ShipmentId;
import com.warehouse.delivery.application.port.secondary.DeliveryRepository;
import com.warehouse.delivery.application.service.DeliveryChangeService;
import com.warehouse.delivery.application.service.DeliveryFinder;
import com.warehouse.commonassets.enumeration.delivery.DeliveryMethod;
import com.warehouse.commonassets.enumeration.delivery.PickupMethod;
import com.warehouse.delivery.domain.event.DeliveryAttemptRecorded;
import com.warehouse.delivery.domain.event.DeliveryCanceled;
import com.warehouse.delivery.domain.event.DeliveryChanged;
import com.warehouse.delivery.domain.event.DeliveryCreated;
import com.warehouse.delivery.domain.event.DeliveryModified;
import com.warehouse.delivery.domain.exception.DeliveryAlreadyExistsException;
import com.warehouse.delivery.domain.exception.DeliveryModificationException;
import com.warehouse.delivery.domain.exception.DeliveryNotFoundException;
import com.warehouse.delivery.domain.model.CreateDeliveryCommand;
import com.warehouse.delivery.domain.model.Delivery;
import com.warehouse.delivery.domain.model.DeliveryFactory;
import com.warehouse.delivery.domain.model.DeriveDeliveryCommand;
import com.warehouse.delivery.domain.vo.DeliveryDestination;
import com.warehouse.delivery.domain.vo.DeliveryOrigin;
import com.warehouse.delivery.domain.vo.DeliverySnapshot;
import com.warehouse.delivery.domain.vo.DeliveryTarget;
import com.warehouse.eventoutbox.application.port.secondary.DomainEventPublisher;

class DeliveryPortImplTest {

    private static final CreateDeliveryCommand COMMAND =
            command(SHIPMENT, PickupMethod.COURIER, DeliveryMethod.COURIER, false);
    private static final DeliveryTarget DERIVED = DeliveryTarget.shipment(new ShipmentId(43L));
    private static final DepartmentId OTHER_DEPARTMENT = new DepartmentId(8L);

    private static final Instant LATER = REQUESTED_AT.plusSeconds(60);

    private final DeliveryRepository deliveryRepository = mock(DeliveryRepository.class);
    private final DeliveryRelationRepository deliveryRelationRepository = mock(DeliveryRelationRepository.class);
    private final DomainEventPublisher domainEventPublisher = mock(DomainEventPublisher.class);
    private final DeliveryFinder deliveryFinder = new DeliveryFinder(deliveryRepository);
    private final DeliveryPort deliveryPort = new DeliveryPortImpl(new DeliveryFactory(Clock.systemUTC()),
            deliveryFinder, new DeliveryChangeService(deliveryFinder, deliveryRepository, domainEventPublisher),
            new DeliveryRelationService(deliveryRelationRepository));

    @Test
    void shouldSaveCreatedDeliveryBeforePublishingEvent() {
        final DeliverySnapshot created = deliveryPort.createDelivery(COMMAND);

        final ArgumentCaptor<DeliveryCreated> event = ArgumentCaptor.forClass(DeliveryCreated.class);
        final InOrder order = inOrder(deliveryRepository, domainEventPublisher);
        order.verify(deliveryRepository).createOrUpdate(any(Delivery.class));
        order.verify(domainEventPublisher).publish(event.capture());
        assertThat(event.getValue().getSnapshot()).isEqualTo(created);
        assertThat(created.target()).isEqualTo(SHIPMENT);
    }

    @Test
    void shouldKeepExistingDeliveryWhenCreationIsRepeatedAfterCancellation() {
        final Delivery canceled = canceledDelivery();
        when(deliveryRepository.findByTarget(SHIPMENT)).thenReturn(List.of(canceled));

        assertThat(deliveryPort.createDelivery(COMMAND)).isEqualTo(canceled.snapshot());

        verifyNothingChanged();
    }

    @Test
    void shouldReverseRouteOfReturnDelivery() {
        when(deliveryRepository.findByTarget(SHIPMENT)).thenReturn(List.of(
                delivery(SHIPMENT, PickupMethod.LOCKER, DeliveryMethod.PICKUP_POINT, false)));

        final DeliverySnapshot returned =
                deliveryPort.createDerivedDelivery(derived(DeliveryDerivationType.RETURN, null));

        assertThat(returned.target()).isEqualTo(DERIVED);
        assertThat(returned.origin()).isEqualTo(new DeliveryOrigin(DESTINATION, PickupMethod.DEPARTMENT, null));
        assertThat(returned.destination()).isEqualTo(new DeliveryDestination(ORIGIN, DeliveryMethod.COURIER, null));
        assertThat(returned.conditions().signatureRequired()).isTrue();
        verify(domainEventPublisher).publish(any(DeliveryCreated.class));
    }

    @Test
    void shouldSendReturnDeliveryToRequestedDepartment() {
        when(deliveryRepository.findByTarget(SHIPMENT)).thenReturn(List.of(shipmentDelivery()));

        final DeliverySnapshot returned =
                deliveryPort.createDerivedDelivery(derived(DeliveryDerivationType.RETURN, OTHER_DEPARTMENT));

        assertThat(returned.destination().departmentId()).isEqualTo(OTHER_DEPARTMENT);
    }

    @Test
    void shouldKeepRouteOfSplitDelivery() {
        final Delivery source = shipmentDelivery();
        when(deliveryRepository.findByTarget(SHIPMENT)).thenReturn(List.of(source));

        final DeliverySnapshot following =
                deliveryPort.createDerivedDelivery(derived(DeliveryDerivationType.SPLIT, OTHER_DEPARTMENT));

        assertThat(following.target()).isEqualTo(DERIVED);
        assertThat(following.origin()).isEqualTo(source.snapshot().origin());
        assertThat(following.destination())
                .isEqualTo(source.snapshot().destination().withDepartment(OTHER_DEPARTMENT));
    }

    @Test
    void shouldFailWhenSourceDeliveryDoesNotExistYet() {
        assertThatThrownBy(() -> deliveryPort.createDerivedDelivery(derived(DeliveryDerivationType.RETURN, null)))
                .isInstanceOf(DeliveryNotFoundException.class);

        verifyNothingChanged();
    }

    @Test
    void shouldNotDeriveSecondDeliveryWhenRequestIsRepeated() {
        when(deliveryRepository.findByTarget(SHIPMENT)).thenReturn(List.of(shipmentDelivery()));
        when(deliveryRepository.findByTarget(DERIVED)).thenReturn(List.of(canceledDelivery()));

        deliveryPort.createDerivedDelivery(derived(DeliveryDerivationType.RETURN, null));
        deliveryPort.createDerivedDelivery(derived(DeliveryDerivationType.REDIRECT, null));

        verifyNothingChanged();
    }

    @ParameterizedTest
    @CsvSource({"RETURN, CANCELED, RETURNED", "REDIRECT, CANCELED, REDIRECTED", "SPLIT, CREATED,"})
    void shouldCloseSourceDeliveryAndLinkIt(final DeliveryDerivationType type, final DeliveryStatus status,
                                            final DeliveryCancelReason reason) {
        final Delivery source = shipmentDelivery();
        when(deliveryRepository.findByTarget(SHIPMENT)).thenReturn(List.of(source));

        final DeliverySnapshot derived = deliveryPort.createDerivedDelivery(derived(type, null));

        assertThat(source.snapshot().status()).isEqualTo(status);
        assertThat(source.snapshot().cancelReason()).isEqualTo(reason);
        verifyLinked(source, derived, DeliveryRelationType.valueOf(type.name()));
    }

    @Test
    void shouldKeepHandedOverDeliveryClosedWhenItIsReturned() {
        final Delivery source = closedDelivery();
        when(deliveryRepository.findByTarget(SHIPMENT)).thenReturn(List.of(source));

        final DeliverySnapshot returned =
                deliveryPort.createDerivedDelivery(derived(DeliveryDerivationType.RETURN, null));

        assertThat(source.snapshot().status()).isEqualTo(DeliveryStatus.CLOSED);
        verify(deliveryRepository, never()).createOrUpdate(source);
        verifyLinked(source, returned, DeliveryRelationType.RETURN);
    }

    @Test
    void shouldReplaceActiveDeliveryWhenDestinationChanges() {
        final Delivery rerouted = shipmentDelivery();
        when(deliveryRepository.findByTarget(SHIPMENT)).thenReturn(List.of(rerouted));

        deliveryPort.changeDestinationDepartment(SHIPMENT, OTHER_DEPARTMENT, USER_ID, LATER);

        final ArgumentCaptor<DeliveryChanged> events = ArgumentCaptor.forClass(DeliveryChanged.class);
        verify(domainEventPublisher, times(2)).publish(events.capture());
        assertThat(events.getAllValues().getFirst()).isInstanceOf(DeliveryCanceled.class);
        assertThat(events.getAllValues().getLast()).isInstanceOf(DeliveryCreated.class);
        assertThat(rerouted.snapshot().cancelReason()).isEqualTo(DeliveryCancelReason.REROUTED);
        final DeliverySnapshot created = events.getAllValues().getLast().getSnapshot();
        assertThat(created.target()).isEqualTo(SHIPMENT);
        assertThat(created.destination().departmentId()).isEqualTo(OTHER_DEPARTMENT);
        verifyLinked(rerouted, created, DeliveryRelationType.REROUTE);
    }

    @Test
    void shouldNotReplaceDeliveryToPickupPointWhenDestinationChanges() {
        final Delivery delivery = delivery(SHIPMENT, PickupMethod.COURIER, DeliveryMethod.PICKUP_POINT, false);
        when(deliveryRepository.findByTarget(SHIPMENT)).thenReturn(List.of(delivery));

        deliveryPort.changeDestinationDepartment(SHIPMENT, OTHER_DEPARTMENT, USER_ID, LATER);

        assertThat(delivery.snapshot().status()).isEqualTo(DeliveryStatus.CREATED);
        verifyNoInteractions(domainEventPublisher, deliveryRelationRepository);
    }

    @Test
    void shouldCancelActiveDeliveryOfTarget() {
        final Delivery delivery = shipmentDelivery();
        when(deliveryRepository.findByTarget(SHIPMENT)).thenReturn(List.of(delivery));

        deliveryPort.notifyCanceled(SHIPMENT, DeliveryCancelReason.SHIPMENT_WITHDRAWN, LATER);

        assertThat(delivery.snapshot().cancelReason()).isEqualTo(DeliveryCancelReason.SHIPMENT_WITHDRAWN);
        verify(domainEventPublisher).publish(any(DeliveryCanceled.class));
    }

    @Test
    void shouldIgnoreCancellationAndRerouteWhenDeliveryIsAlreadyFinished() {
        when(deliveryRepository.findByTarget(SHIPMENT)).thenReturn(List.of(canceledDelivery()));

        deliveryPort.changeDestinationDepartment(SHIPMENT, OTHER_DEPARTMENT, USER_ID, LATER);
        deliveryPort.notifyCanceled(SHIPMENT, DeliveryCancelReason.SHIPMENT_WITHDRAWN, LATER);

        verifyNothingChanged();
    }

    @Test
    void shouldFailCancellationAndRerouteWhenDeliveryWasNotCreatedYet() {
        assertThatThrownBy(() -> deliveryPort.notifyCanceled(SHIPMENT, DeliveryCancelReason.SHIPMENT_WITHDRAWN,
                LATER))
                .isInstanceOf(DeliveryNotFoundException.class);
        assertThatThrownBy(() -> deliveryPort.changeDestinationDepartment(SHIPMENT, OTHER_DEPARTMENT, USER_ID, LATER))
                .isInstanceOf(DeliveryNotFoundException.class);

        verifyNothingChanged();
    }

    @Test
    void shouldCreateDeliveryManuallyAfterPreviousOneWasCanceled() {
        when(deliveryRepository.findByTarget(SHIPMENT)).thenReturn(List.of(canceledDelivery()));

        final DeliverySnapshot created = deliveryPort.createDelivery(manual());

        assertThat(created.status()).isEqualTo(DeliveryStatus.CREATED);
        verify(domainEventPublisher).publish(any(DeliveryCreated.class));
    }

    @Test
    void shouldRefuseManualCreationWhenTargetAlreadyHasDelivery() {
        when(deliveryRepository.findTargetIdsWithCurrentDelivery(SHIPMENT.type(), Set.of(SHIPMENT.id())))
                .thenReturn(Set.of(SHIPMENT.id()));

        assertThatThrownBy(() -> deliveryPort.createDelivery(manual()))
                .isInstanceOf(DeliveryAlreadyExistsException.class);

        verifyNothingChanged();
    }

    @Test
    void shouldNotifyAttemptFailed() {
        final DeliveryId deliveryId = stored(shipmentDelivery());

        final DeliverySnapshot changed = deliveryPort.notifyAttemptFailed(deliveryId,
                DeliveryAttemptResult.RECIPIENT_UNAVAILABLE, null, BY_COURIER);

        assertThat(changed.steps()).hasSize(2);
        verify(deliveryRepository).createOrUpdate(any(Delivery.class));
        verify(domainEventPublisher).publish(any(DeliveryAttemptRecorded.class));
    }

    @Test
    void shouldNeitherSaveNorPublishWhenNothingChanged() {
        final DeliveryId deliveryId = stored(shipmentDelivery());

        deliveryPort.unassignCourier(deliveryId);

        verify(deliveryRepository, never()).createOrUpdate(any());
        verifyNoInteractions(domainEventPublisher);
    }

    @Test
    void shouldNeitherSaveNorPublishWhenChangeIsRefused() {
        final DeliveryId deliveryId = stored(closedDelivery());

        assertThatThrownBy(() -> deliveryPort.assignCourier(deliveryId, COURIER))
                .isInstanceOf(DeliveryModificationException.class);

        verify(deliveryRepository, never()).createOrUpdate(any());
        verifyNoInteractions(domainEventPublisher);
    }

    @Test
    void shouldThrowExceptionWhenDeliveryDoesNotExist() {
        final DeliveryId deliveryId = DeliveryId.generate();
        when(deliveryRepository.findById(deliveryId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> deliveryPort.findDelivery(deliveryId)).isInstanceOf(DeliveryNotFoundException.class);
    }

    private DeliveryId stored(final Delivery delivery) {
        final DeliveryId deliveryId = delivery.snapshot().deliveryId();
        when(deliveryRepository.findById(deliveryId)).thenReturn(Optional.of(delivery));
        return deliveryId;
    }

    private static CreateDeliveryCommand manual() {
        return new CreateDeliveryCommand(SHIPMENT, COMMAND.origin(), COMMAND.destination(), null,
                COMMAND.conditions(), USER_ID, null);
    }

    private void verifyLinked(final Delivery earlier, final DeliverySnapshot later, final DeliveryRelationType type) {
        final ArgumentCaptor<DeliveryRelation> relation = ArgumentCaptor.forClass(DeliveryRelation.class);
        verify(deliveryRelationRepository).save(relation.capture());
        assertThat(relation.getValue().connects(earlier.snapshot().deliveryId(), later.deliveryId(), type)).isTrue();
    }

    private void verifyNothingChanged() {
        verifyNoInteractions(deliveryRelationRepository);
        verify(deliveryRepository, never()).createOrUpdate(any());
        verifyNoInteractions(domainEventPublisher);
    }

    private static DeriveDeliveryCommand derived(final DeliveryDerivationType type,
                                                 final DepartmentId destinationDepartmentId) {
        return new DeriveDeliveryCommand(DERIVED, SHIPMENT, type, destinationDepartmentId, true, USER_ID,
                REQUESTED_AT);
    }
}
