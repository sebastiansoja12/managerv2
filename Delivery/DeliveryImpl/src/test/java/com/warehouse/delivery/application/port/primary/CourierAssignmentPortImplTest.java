package com.warehouse.delivery.application.port.primary;

import static com.warehouse.delivery.domain.model.DeliveryFixture.*;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.time.Clock;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import com.warehouse.commonassets.enumeration.delivery.CourierAssignmentDateField;
import com.warehouse.commonassets.identificator.DeliveryId;
import com.warehouse.commonassets.identificator.ShipmentId;
import com.warehouse.delivery.api.exception.DeliveryChangedConcurrentlyException;
import com.warehouse.delivery.application.port.primary.command.AssignAwaitingCourierCommand;
import com.warehouse.delivery.application.port.secondary.DeliveryRepository;
import com.warehouse.delivery.application.service.DeliveryFinder;
import com.warehouse.delivery.domain.event.DeliveryModified;
import com.warehouse.delivery.domain.exception.DeliveryModificationException;
import com.warehouse.delivery.domain.exception.DeliveryNotFoundException;
import com.warehouse.delivery.domain.model.Delivery;
import com.warehouse.delivery.domain.vo.AwaitingCourierDelivery;
import com.warehouse.delivery.domain.vo.AwaitingCourierQuery;
import com.warehouse.delivery.domain.vo.DeliveryAssignmentCursor;
import com.warehouse.delivery.domain.vo.DeliveryTimeRange;
import com.warehouse.eventoutbox.application.port.secondary.DomainEventPublisher;

class CourierAssignmentPortImplTest {

    private static final Long VERSION = 3L;

    private final DeliveryRepository deliveryRepository = mock(DeliveryRepository.class);
    private final DomainEventPublisher domainEventPublisher = mock(DomainEventPublisher.class);
    private final CourierAssignmentPort courierAssignmentPort = new CourierAssignmentPortImpl(
            new DeliveryFinder(deliveryRepository), deliveryRepository, domainEventPublisher,
            Clock.fixed(REQUESTED_AT, ZoneOffset.UTC));

    @Test
    void shouldAssignCourierAndPublishOneEventWithoutChangingStatus() {
        final Delivery delivery = stored(awaitingCourierAtDestination(new ShipmentId(1L)));
        when(deliveryRepository.assignCourier(delivery)).thenReturn(true);
        final ArgumentCaptor<DeliveryModified> event = ArgumentCaptor.forClass(DeliveryModified.class);

        assign(delivery.deliveryId(), VERSION);

        verify(domainEventPublisher, times(1)).publish(event.capture());
        assertThat(event.getValue().getSnapshot()).isEqualTo(delivery.snapshot());
        assertThat(delivery.snapshot().carrier()).isEqualTo(COURIER);
        assertThat(delivery.snapshot().status()).isEqualTo(
                awaitingCourierAtDestination(new ShipmentId(1L)).snapshot().status());
    }

    @Test
    void shouldRefuseDeliveryChangedAfterItWasRead() {
        final Delivery delivery = stored(awaitingCourierAtDestination(new ShipmentId(1L)));

        assertThatThrownBy(() -> assign(delivery.deliveryId(), VERSION - 1))
                .isInstanceOf(DeliveryChangedConcurrentlyException.class);

        assertThat(delivery.snapshot().carrier()).isNull();
        verify(deliveryRepository, never()).assignCourier(any());
        verifyNoInteractions(domainEventPublisher);
    }

    @Test
    void shouldNotPublishEventWhenDeliveryChangesDuringAssignment() {
        final Delivery delivery = stored(awaitingCourierAtDestination(new ShipmentId(1L)));
        when(deliveryRepository.assignCourier(delivery)).thenReturn(false);

        assertThatThrownBy(() -> assign(delivery.deliveryId(), VERSION))
                .isInstanceOf(DeliveryChangedConcurrentlyException.class);

        verifyNoInteractions(domainEventPublisher);
    }

    @Test
    void shouldRefuseDeliveryThatIsNotAwaitingCourier() {
        final Delivery delivery = stored(shipmentDelivery());

        assertThatThrownBy(() -> assign(delivery.deliveryId(), VERSION))
                .isInstanceOf(DeliveryModificationException.class);

        verify(deliveryRepository, never()).assignCourier(any());
        verifyNoInteractions(domainEventPublisher);
    }

    @Test
    void shouldThrowExceptionWhenDeliveryDoesNotExist() {
        assertThatThrownBy(() -> assign(new DeliveryId("missing"), VERSION))
                .isInstanceOf(DeliveryNotFoundException.class);
    }

    @Test
    void shouldFindAwaitingDeliveriesAndCountActiveOnes() {
        final AwaitingCourierQuery query = new AwaitingCourierQuery(DESTINATION,
                CourierAssignmentDateField.DESTINATION_ARRIVAL,
                new DeliveryTimeRange(ARRIVED_AT.minusDays(1), ARRIVED_AT.plusDays(1)), null, 10);
        final Delivery delivery = awaitingCourierAtDestination(new ShipmentId(1L));
        final AwaitingCourierDelivery awaiting = AwaitingCourierDelivery.of(delivery,
                new DeliveryAssignmentCursor(ARRIVED_AT, delivery.deliveryId()));
        when(deliveryRepository.findAwaitingCourier(query)).thenReturn(List.of(awaiting));
        when(deliveryRepository.countActiveBySupplier(COURIER.supplierId())).thenReturn(4L);

        assertThat(courierAssignmentPort.findAwaitingCourier(query)).containsExactly(awaiting);
        assertThat(courierAssignmentPort.countActiveDeliveries(COURIER.supplierId())).isEqualTo(4L);
    }

    private void assign(final DeliveryId deliveryId, final Long version) {
        courierAssignmentPort.assignAwaitingCourier(new AssignAwaitingCourierCommand(deliveryId, version, COURIER));
    }

    private Delivery stored(final Delivery delivery) {
        delivery.applyPersistedVersion(VERSION);
        when(deliveryRepository.findById(delivery.deliveryId())).thenReturn(Optional.of(delivery));
        return delivery;
    }
}
