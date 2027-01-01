package com.warehouse.logisticsdelivery.application.port.primary;

import com.warehouse.commonassets.enumeration.DeliveryStatus;
import com.warehouse.commonassets.identificator.DeliveryId;
import com.warehouse.commonassets.identificator.DepartmentId;
import com.warehouse.commonassets.identificator.ShipmentId;
import com.warehouse.commonassets.identificator.SupplierId;
import com.warehouse.commonassets.identificator.VehicleId;
import com.warehouse.eventoutbox.application.port.secondary.DomainEventPublisher;
import com.warehouse.logisticsdelivery.DeliveryFixture;
import com.warehouse.logisticsdelivery.application.port.primary.command.CourierWorkFilter;
import com.warehouse.logisticsdelivery.application.port.primary.command.ReassignCourierWorkCommand;
import com.warehouse.logisticsdelivery.application.port.primary.command.SearchCourierWorkCommand;
import com.warehouse.logisticsdelivery.application.port.primary.result.DeliveryReadItem;
import com.warehouse.logisticsdelivery.application.port.primary.result.DeliveryReadPage;
import com.warehouse.logisticsdelivery.application.port.secondary.DeliveryReadModelRepository;
import com.warehouse.logisticsdelivery.application.port.secondary.DeliveryRepository;
import com.warehouse.logisticsdelivery.application.service.CourierWorkCalculator;
import com.warehouse.logisticsdelivery.application.service.CourierWorkReassigner;
import com.warehouse.logisticsdelivery.application.service.DeliveryChangeService;
import com.warehouse.logisticsdelivery.application.service.DeliveryFinder;
import com.warehouse.commonassets.enumeration.delivery.CourierWorkState;
import com.warehouse.logisticsdelivery.domain.enumeration.DeliveryLifecycleStatus;
import com.warehouse.logisticsdelivery.domain.enumeration.DeliveryMethod;
import com.warehouse.logisticsdelivery.domain.enumeration.DeliveryTargetType;
import com.warehouse.logisticsdelivery.domain.enumeration.DeliveryType;
import com.warehouse.logisticsdelivery.domain.event.DeliveryModified;
import com.warehouse.logisticsdelivery.domain.model.Delivery;
import com.warehouse.logisticsdelivery.domain.vo.CourierWorkSummary;
import com.warehouse.logisticsdelivery.infrastructure.adapter.secondary.OldCourierWorkServiceAdapter;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class CourierWorkPortImplTest {

    private static final DepartmentId DEPARTMENT_ID = new DepartmentId(5L);
    private static final SupplierId COURIER_ID = new SupplierId(30L);
    private static final SupplierId NEXT_COURIER_ID = new SupplierId(31L);
    private static final VehicleId NEXT_VEHICLE_ID = new VehicleId(7L);
    private static final LocalDate TODAY = LocalDate.of(2026, 12, 23);

    private final DeliveryReadModelRepository repository = mock(DeliveryReadModelRepository.class);

    private final DeliveryRepository deliveryRepository = mock(DeliveryRepository.class);

    private final DomainEventPublisher domainEventPublisher = mock(DomainEventPublisher.class);

    private final CourierWorkPort courierWorkPort = new CourierWorkPortImpl(
            new OldCourierWorkServiceAdapter(this.repository, new CourierWorkCalculator(this.repository),
                    new CourierWorkReassigner(new DeliveryFinder(this.deliveryRepository),
                            new DeliveryChangeService(this.deliveryRepository, this.domainEventPublisher))),
            Clock.fixed(Instant.parse("2026-12-23T10:00:00Z"), ZoneOffset.UTC));

    @Test
    void shouldCountWorkPerCourierAndWithoutCourier() {
        when(this.repository.findCourierWork(filter(CourierWorkState.TO_DO)))
                .thenReturn(List.of(item(COURIER_ID), item(COURIER_ID), item(null)));
        when(this.repository.findCourierWork(filter(CourierWorkState.FAILED))).thenReturn(List.of(item(COURIER_ID)));
        when(this.repository.findCourierWork(filter(CourierWorkState.COMPLETED)))
                .thenReturn(List.of(item(new SupplierId(31L))));

        assertThat(this.courierWorkPort.summarize(DEPARTMENT_ID)).containsExactlyInAnyOrder(
                new CourierWorkSummary(COURIER_ID, 2, 1, 0),
                new CourierWorkSummary(null, 1, 0, 0),
                new CourierWorkSummary(new SupplierId(31L), 0, 0, 1));
    }

    @Test
    void shouldSearchCompletedWorkOfTheCurrentDay() {
        final DeliveryReadPage page = new DeliveryReadPage(List.of(item(COURIER_ID)), 1, 25, false);
        when(this.repository.searchCourierWork(filter(CourierWorkState.COMPLETED), COURIER_ID, 1, 25))
                .thenReturn(page);

        assertThat(this.courierWorkPort.search(new SearchCourierWorkCommand(DEPARTMENT_ID, COURIER_ID,
                CourierWorkState.COMPLETED, 1, 25))).isEqualTo(page);
    }

    @Test
    void shouldMoveWronglyScannedDeliveriesToAnotherCourier() {
        final Delivery first = heldBy(COURIER_ID, 10L);
        final Delivery second = heldBy(COURIER_ID, 11L);

        assertThat(reassign(first, second)).containsExactly(first.getDeliveryId(), second.getDeliveryId());

        assertThat(List.of(first.getSupplierId(), second.getSupplierId())).containsOnly(NEXT_COURIER_ID);
        assertThat(first.getVehicleId()).isEqualTo(NEXT_VEHICLE_ID);
        verify(this.domainEventPublisher, times(2)).publish(any(DeliveryModified.class));
    }

    @Test
    void shouldSkipCanceledDeliveryAndDeliveryTakenByAnotherCourier() {
        final SupplierId otherCourierId = new SupplierId(33L);
        final Delivery taken = heldBy(otherCourierId, 10L);
        final Delivery canceled = heldBy(COURIER_ID, 11L);
        canceled.markAsCanceled();

        assertThat(reassign(taken, canceled)).isEmpty();

        assertThat(taken.getSupplierId()).isEqualTo(otherCourierId);
        assertThat(canceled.getSupplierId()).isEqualTo(COURIER_ID);
        verify(this.deliveryRepository, never()).createOrUpdate(any());
    }

    private List<DeliveryId> reassign(final Delivery... deliveries) {
        return this.courierWorkPort.reassign(new ReassignCourierWorkCommand(
                List.of(deliveries).stream().map(Delivery::getDeliveryId).toList(), COURIER_ID, NEXT_COURIER_ID,
                NEXT_VEHICLE_ID));
    }

    private Delivery heldBy(final SupplierId supplierId, final long shipmentId) {
        final Delivery delivery = DeliveryFixture.localCourierShipmentDelivery(new ShipmentId(shipmentId));
        delivery.assignSupplier(supplierId, null);
        when(this.deliveryRepository.findById(delivery.getDeliveryId())).thenReturn(Optional.of(delivery));
        return delivery;
    }

    private CourierWorkFilter filter(final CourierWorkState state) {
        return new CourierWorkFilter(DEPARTMENT_ID, state, TODAY);
    }

    private DeliveryReadItem item(final SupplierId supplierId) {
        return new DeliveryReadItem(new DeliveryId("delivery"), new ShipmentId(10L), DeliveryTargetType.SHIPMENT, "10",
                DeliveryType.OUTBOUND, DeliveryStatus.DEPOT, DeliveryLifecycleStatus.CREATED, DEPARTMENT_ID,
                DEPARTMENT_ID, DEPARTMENT_ID, DeliveryMethod.COURIER, 1, TODAY.atStartOfDay(), null, supplierId,
                DeliveryStatus.DEPOT);
    }
}
