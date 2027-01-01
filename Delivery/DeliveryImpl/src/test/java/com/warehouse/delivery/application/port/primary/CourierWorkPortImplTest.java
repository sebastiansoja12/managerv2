package com.warehouse.delivery.application.port.primary;

import static com.warehouse.delivery.domain.model.DeliveryFixture.*;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

import org.junit.jupiter.api.Test;

import com.warehouse.commonassets.enumeration.delivery.CourierWorkState;
import com.warehouse.commonassets.enumeration.delivery.DeliveryMethod;
import com.warehouse.commonassets.enumeration.delivery.DeliveryStatus;
import com.warehouse.commonassets.enumeration.delivery.DeliveryStepStatus;
import com.warehouse.commonassets.identificator.DeliveryId;
import com.warehouse.commonassets.identificator.ShipmentId;
import com.warehouse.commonassets.identificator.SupplierId;
import com.warehouse.delivery.application.port.primary.command.CourierWorkFilter;
import com.warehouse.delivery.application.port.primary.command.SearchCourierWorkCommand;
import com.warehouse.delivery.application.port.primary.command.TransferToCourierCommand;
import com.warehouse.delivery.application.port.primary.result.DeliveryReadItem;
import com.warehouse.delivery.application.port.primary.result.DeliveryReadPage;
import com.warehouse.delivery.application.port.secondary.DeliveryReadModelRepository;
import com.warehouse.delivery.application.port.secondary.DeliveryRepository;
import com.warehouse.delivery.application.service.CourierWorkCalculator;
import com.warehouse.delivery.application.service.DeliveryChangeService;
import com.warehouse.delivery.application.service.DeliveryFinder;
import com.warehouse.delivery.domain.event.DeliveryModified;
import com.warehouse.delivery.domain.exception.DeliveryNotFoundException;
import com.warehouse.delivery.domain.model.Delivery;
import com.warehouse.delivery.domain.vo.CourierWorkSummary;
import com.warehouse.eventoutbox.application.port.secondary.DomainEventPublisher;

class CourierWorkPortImplTest {

    private static final LocalDate TODAY = LocalDate.of(2026, 12, 28);

    private final DeliveryReadModelRepository readModelRepository = mock(DeliveryReadModelRepository.class);
    private final DeliveryRepository deliveryRepository = mock(DeliveryRepository.class);
    private final DomainEventPublisher domainEventPublisher = mock(DomainEventPublisher.class);
    private final DeliveryFinder deliveryFinder = new DeliveryFinder(deliveryRepository);
    private final CourierWorkPort courierWorkPort = new CourierWorkPortImpl(readModelRepository,
            new CourierWorkCalculator(readModelRepository), deliveryFinder,
            new DeliveryChangeService(deliveryFinder, deliveryRepository, domainEventPublisher));

    @Test
    void shouldCountWorkPerCourierAndWithoutCourier() {
        when(readModelRepository.findCourierWork(filter(CourierWorkState.TO_DO))).thenReturn(
                List.of(item(COURIER.supplierId()), item(COURIER.supplierId()), item(null)));
        when(readModelRepository.findCourierWork(filter(CourierWorkState.FAILED)))
                .thenReturn(List.of(item(COURIER.supplierId())));
        when(readModelRepository.findCourierWork(filter(CourierWorkState.COMPLETED)))
                .thenReturn(List.of(item(OTHER_COURIER.supplierId())));

        assertThat(courierWorkPort.findCourierWorkSummaries(DESTINATION, TODAY)).containsExactlyInAnyOrder(
                new CourierWorkSummary(COURIER.supplierId(), 2, 1, 0),
                new CourierWorkSummary(null, 1, 0, 0),
                new CourierWorkSummary(OTHER_COURIER.supplierId(), 0, 0, 1));
    }

    @Test
    void shouldFindPageOfCourierWork() {
        final SearchCourierWorkCommand command = new SearchCourierWorkCommand(filter(CourierWorkState.COMPLETED),
                COURIER.supplierId(), 1, 25);
        final DeliveryReadPage page = new DeliveryReadPage(List.of(item(COURIER.supplierId())), 1, 25, false);
        when(readModelRepository.searchCourierWork(command)).thenReturn(page);

        assertThat(courierWorkPort.findCourierWork(command)).isEqualTo(page);
    }

    @Test
    void shouldTransferDeliveriesHeldByGivenCourier() {
        final Delivery first = stored(assignedTo(new ShipmentId(1L), COURIER.supplierId()));
        final Delivery second = stored(assignedTo(new ShipmentId(2L), COURIER.supplierId()));

        transfer(first, second);

        assertThat(courierWorkPort.findDeliveries(List.of(first.deliveryId(), second.deliveryId())))
                .hasSize(2)
                .allSatisfy(delivery -> assertThat(delivery.carrier()).isEqualTo(OTHER_COURIER));
        verify(domainEventPublisher, times(2)).publish(any(DeliveryModified.class));
    }

    @Test
    void shouldSkipFinishedDeliveryAndDeliveryTakenByAnotherCourier() {
        final Delivery taken = stored(assignedTo(new ShipmentId(1L), new SupplierId(33L)));
        final Delivery closed = stored(closedDelivery());

        transfer(taken, closed);

        assertThat(taken.snapshot().carrier().supplierId()).isEqualTo(new SupplierId(33L));
        verify(deliveryRepository, never()).createOrUpdate(any());
        verify(domainEventPublisher, never()).publish(any());
    }

    @Test
    void shouldThrowExceptionWhenTransferredDeliveryDoesNotExist() {
        assertThatThrownBy(() -> courierWorkPort.transferToCourier(new TransferToCourierCommand(
                List.of(new DeliveryId("missing")), COURIER.supplierId(), OTHER_COURIER)))
                .isInstanceOf(DeliveryNotFoundException.class);
    }

    private void transfer(final Delivery... deliveries) {
        courierWorkPort.transferToCourier(new TransferToCourierCommand(
                Stream.of(deliveries).map(Delivery::deliveryId).toList(), COURIER.supplierId(), OTHER_COURIER));
    }

    private Delivery stored(final Delivery delivery) {
        when(deliveryRepository.findById(delivery.deliveryId())).thenReturn(Optional.of(delivery));
        return delivery;
    }

    private static CourierWorkFilter filter(final CourierWorkState state) {
        return new CourierWorkFilter(DESTINATION, state, TODAY);
    }

    private static DeliveryReadItem item(final SupplierId supplierId) {
        return new DeliveryReadItem(new DeliveryId("delivery"), SHIPMENT, DeliveryStatus.IN_PROGRESS, ORIGIN,
                DESTINATION, DESTINATION, DeliveryMethod.COURIER, 2, CREATED_AT, null, supplierId,
                DeliveryStepStatus.ACCEPTED, null);
    }
}
