package com.warehouse.delivery.infrastructure.adapter.primary;

import static com.warehouse.delivery.domain.model.DeliveryFixture.*;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.time.Clock;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;

import com.warehouse.commonassets.enumeration.delivery.CourierAssignmentDateField;
import com.warehouse.commonassets.identificator.DeliveryId;
import com.warehouse.commonassets.identificator.ShipmentId;
import com.warehouse.delivery.api.CourierAssignmentApiService;
import com.warehouse.delivery.api.dto.AssignmentPositionDto;
import com.warehouse.delivery.api.dto.AwaitingCourierDeliveryDto;
import com.warehouse.delivery.api.dto.AwaitingCourierQueryDto;
import com.warehouse.delivery.api.dto.CourierAssignmentDto;
import com.warehouse.delivery.api.dto.DeliveryTargetDto;
import com.warehouse.delivery.application.port.primary.CourierAssignmentPortImpl;
import com.warehouse.delivery.application.port.secondary.DeliveryRepository;
import com.warehouse.delivery.application.service.DeliveryFinder;
import com.warehouse.delivery.domain.model.Delivery;
import com.warehouse.delivery.domain.vo.AwaitingCourierDelivery;
import com.warehouse.delivery.domain.vo.AwaitingCourierQuery;
import com.warehouse.delivery.domain.vo.DeliveryAssignmentCursor;
import com.warehouse.delivery.domain.vo.DeliveryTimeRange;
import com.warehouse.delivery.infrastructure.adapter.primary.mapper.CourierAssignmentDtoMapper;
import com.warehouse.eventoutbox.application.port.secondary.DomainEventPublisher;

class CourierAssignmentApiServiceAdapterTest {

    private static final DeliveryId PREVIOUS = new DeliveryId("previous");

    private final DeliveryRepository deliveryRepository = mock(DeliveryRepository.class);
    private final CourierAssignmentApiService courierAssignmentApiService = new CourierAssignmentApiServiceAdapter(
            new CourierAssignmentPortImpl(new DeliveryFinder(deliveryRepository), deliveryRepository,
                    mock(DomainEventPublisher.class), Clock.systemUTC()), new CourierAssignmentDtoMapper());

    @Test
    void shouldReturnAwaitingDeliveryWithAllFields() {
        final Delivery delivery = awaitingCourierAtDestination(new ShipmentId(7L));
        delivery.applyPersistedVersion(3L);
        when(deliveryRepository.findAwaitingCourier(new AwaitingCourierQuery(DESTINATION,
                CourierAssignmentDateField.CREATION, new DeliveryTimeRange(ARRIVED_AT, CREATED_AT),
                new DeliveryAssignmentCursor(ARRIVED_AT, PREVIOUS), 50))).thenReturn(List.of(
                AwaitingCourierDelivery.of(delivery, new DeliveryAssignmentCursor(CREATED_AT, delivery.deliveryId()))));

        assertThat(courierAssignmentApiService.findAwaitingCourier(new AwaitingCourierQueryDto(DESTINATION,
                CourierAssignmentDateField.CREATION, ARRIVED_AT, CREATED_AT,
                new AssignmentPositionDto(ARRIVED_AT, PREVIOUS), 50))).containsExactly(
                new AwaitingCourierDeliveryDto(delivery.deliveryId(),
                        new DeliveryTargetDto(delivery.target().type(), "7"), 3L, true, true,
                        new AssignmentPositionDto(CREATED_AT, delivery.deliveryId())));
    }

    @Test
    void shouldAssignCourierWithVehicle() {
        final Delivery delivery = awaitingCourierAtDestination(new ShipmentId(7L));
        delivery.applyPersistedVersion(3L);
        when(deliveryRepository.findById(delivery.deliveryId())).thenReturn(Optional.of(delivery));
        when(deliveryRepository.assignCourier(delivery)).thenReturn(true);

        courierAssignmentApiService.assignAwaitingCourier(new CourierAssignmentDto(delivery.deliveryId(), 3L,
                COURIER.supplierId(), COURIER.vehicleId()));

        assertThat(delivery.snapshot().carrier()).isEqualTo(COURIER);
    }
}
