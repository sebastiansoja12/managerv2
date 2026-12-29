package com.warehouse.delivery.application.port.primary;

import static com.warehouse.delivery.domain.model.DeliveryFixture.*;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.time.Clock;
import java.util.Optional;
import java.util.Set;

import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.InOrder;

import com.warehouse.commonassets.enumeration.delivery.DeliveryAttemptResult;
import com.warehouse.commonassets.enumeration.delivery.DeliveryCancelReason;
import com.warehouse.commonassets.identificator.DeliveryId;
import com.warehouse.delivery.application.port.secondary.DeliveryRepository;
import com.warehouse.delivery.application.service.DeliveryChangeService;
import com.warehouse.delivery.application.service.DeliveryFinder;
import com.warehouse.commonassets.enumeration.delivery.DeliveryMethod;
import com.warehouse.commonassets.enumeration.delivery.PickupMethod;
import com.warehouse.delivery.domain.event.DeliveryAttemptRecorded;
import com.warehouse.delivery.domain.event.DeliveryCreated;
import com.warehouse.delivery.domain.exception.DeliveryAlreadyExistsException;
import com.warehouse.delivery.domain.exception.DeliveryModificationException;
import com.warehouse.delivery.domain.exception.DeliveryNotFoundException;
import com.warehouse.delivery.domain.model.CreateDeliveryCommand;
import com.warehouse.delivery.domain.model.Delivery;
import com.warehouse.delivery.domain.model.DeliveryFactory;
import com.warehouse.delivery.domain.vo.DeliverySnapshot;
import com.warehouse.eventoutbox.application.port.secondary.DomainEventPublisher;

class DeliveryPortImplTest {

    private static final CreateDeliveryCommand COMMAND =
            command(SHIPMENT, PickupMethod.COURIER, DeliveryMethod.COURIER, false);

    private final DeliveryRepository deliveryRepository = mock(DeliveryRepository.class);
    private final DomainEventPublisher domainEventPublisher = mock(DomainEventPublisher.class);
    private final DeliveryFinder deliveryFinder = new DeliveryFinder(deliveryRepository);
    private final DeliveryPort deliveryPort = new DeliveryPortImpl(new DeliveryFactory(Clock.systemUTC()),
            deliveryFinder, new DeliveryChangeService(deliveryFinder, deliveryRepository, domainEventPublisher));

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
    void shouldRefuseSecondDeliveryOfSameTarget() {
        when(deliveryRepository.findTargetIdsWithCurrentDelivery(SHIPMENT.type(), Set.of(SHIPMENT.id())))
                .thenReturn(Set.of(SHIPMENT.id()));

        assertThatThrownBy(() -> deliveryPort.createDelivery(COMMAND))
                .isInstanceOf(DeliveryAlreadyExistsException.class);

        verify(deliveryRepository, never()).createOrUpdate(any());
        verifyNoInteractions(domainEventPublisher);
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
        final DeliveryId deliveryId = stored(canceledDelivery());

        deliveryPort.notifyCanceled(deliveryId, DeliveryCancelReason.MANUAL);

        verify(deliveryRepository, never()).createOrUpdate(any());
        verifyNoInteractions(domainEventPublisher);
    }

    @Test
    void shouldNeitherSaveNorPublishWhenChangeIsRefused() {
        final DeliveryId deliveryId = stored(closedDelivery());

        assertThatThrownBy(() -> deliveryPort.notifySentOut(deliveryId, BY_COURIER))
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
}
