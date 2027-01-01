package com.warehouse.delivery.infrastructure.adapter.primary;

import static com.warehouse.delivery.domain.model.DeliveryFixture.*;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;

import com.warehouse.commonassets.enumeration.delivery.CourierWorkState;
import com.warehouse.commonassets.enumeration.delivery.DeliveryAttemptResult;
import com.warehouse.commonassets.enumeration.delivery.DeliveryMethod;
import com.warehouse.commonassets.enumeration.delivery.DeliveryStatus;
import com.warehouse.commonassets.enumeration.delivery.DeliveryStepStatus;
import com.warehouse.commonassets.identificator.DeliveryId;
import com.warehouse.commonassets.identificator.ShipmentId;
import com.warehouse.delivery.api.CourierWorkApiService;
import com.warehouse.delivery.api.dto.CourierTransferDto;
import com.warehouse.delivery.api.dto.CourierWorkItemDto;
import com.warehouse.delivery.api.dto.CourierWorkPageDto;
import com.warehouse.delivery.api.dto.CourierWorkQueryDto;
import com.warehouse.delivery.api.dto.CourierWorkSummaryDto;
import com.warehouse.delivery.api.dto.DeliveryDto;
import com.warehouse.delivery.api.dto.DeliveryTargetDto;
import com.warehouse.delivery.application.port.primary.CourierWorkPortImpl;
import com.warehouse.delivery.application.port.primary.command.CourierWorkFilter;
import com.warehouse.delivery.application.port.primary.command.SearchCourierWorkCommand;
import com.warehouse.delivery.application.port.primary.result.DeliveryReadItem;
import com.warehouse.delivery.application.port.primary.result.DeliveryReadPage;
import com.warehouse.delivery.application.port.secondary.DeliveryReadModelRepository;
import com.warehouse.delivery.application.port.secondary.DeliveryRepository;
import com.warehouse.delivery.application.service.CourierWorkCalculator;
import com.warehouse.delivery.application.service.DeliveryChangeService;
import com.warehouse.delivery.application.service.DeliveryFinder;
import com.warehouse.delivery.domain.model.Delivery;
import com.warehouse.delivery.infrastructure.adapter.primary.mapper.CourierWorkDtoMapper;
import com.warehouse.delivery.infrastructure.adapter.primary.mapper.DeliveryApiDtoMapper;
import com.warehouse.eventoutbox.application.port.secondary.DomainEventPublisher;

class CourierWorkApiServiceAdapterTest {

    private static final LocalDate TODAY = LocalDate.of(2026, 12, 28);
    private static final DeliveryReadItem ITEM = new DeliveryReadItem(new DeliveryId("delivery"), SHIPMENT,
            DeliveryStatus.IN_PROGRESS, ORIGIN, DESTINATION, DESTINATION, DeliveryMethod.COURIER, 3, CREATED_AT,
            OCCURRED_AT, COURIER.supplierId(), DeliveryStepStatus.ATTEMPT_FAILED, DeliveryAttemptResult.REJECTED);

    private final DeliveryReadModelRepository readModelRepository = mock(DeliveryReadModelRepository.class);
    private final DeliveryRepository deliveryRepository = mock(DeliveryRepository.class);
    private final DeliveryFinder deliveryFinder = new DeliveryFinder(deliveryRepository);
    private final CourierWorkApiService courierWorkApiService = new CourierWorkApiServiceAdapter(
            new CourierWorkPortImpl(readModelRepository, new CourierWorkCalculator(readModelRepository),
                    deliveryFinder, new DeliveryChangeService(deliveryFinder, deliveryRepository,
                    mock(DomainEventPublisher.class))), new CourierWorkDtoMapper(), new DeliveryApiDtoMapper());

    @Test
    void shouldReturnSummaries() {
        when(readModelRepository.findCourierWork(new CourierWorkFilter(DESTINATION, CourierWorkState.FAILED, TODAY)))
                .thenReturn(List.of(ITEM));

        assertThat(courierWorkApiService.findCourierWorkSummaries(DESTINATION, TODAY))
                .containsExactly(new CourierWorkSummaryDto(COURIER.supplierId(), 0, 1, 0));
    }

    @Test
    void shouldReturnPageWithAllFields() {
        when(readModelRepository.searchCourierWork(new SearchCourierWorkCommand(
                new CourierWorkFilter(DESTINATION, CourierWorkState.FAILED, TODAY), COURIER.supplierId(), 2, 10)))
                .thenReturn(new DeliveryReadPage(List.of(ITEM), 2, 10, true));

        assertThat(courierWorkApiService.findCourierWork(new CourierWorkQueryDto(DESTINATION,
                CourierWorkState.FAILED, TODAY, COURIER.supplierId(), 2, 10))).isEqualTo(new CourierWorkPageDto(
                List.of(new CourierWorkItemDto(ITEM.deliveryId(),
                        new DeliveryTargetDto(SHIPMENT.type(), SHIPMENT.id()), DeliveryStatus.IN_PROGRESS, ORIGIN,
                        DESTINATION, DESTINATION, DeliveryMethod.COURIER, 3, CREATED_AT, OCCURRED_AT,
                        COURIER.supplierId(), DeliveryStepStatus.ATTEMPT_FAILED, DeliveryAttemptResult.REJECTED)),
                2, 10, true));
    }

    @Test
    void shouldTransferDeliveryAndTakeItAwayFromCourier() {
        final Delivery delivery = assignedTo(new ShipmentId(1L), COURIER.supplierId());
        when(deliveryRepository.findById(delivery.deliveryId())).thenReturn(Optional.of(delivery));
        final List<DeliveryId> deliveryIds = List.of(delivery.deliveryId());

        courierWorkApiService.transferToCourier(new CourierTransferDto(deliveryIds, COURIER.supplierId(),
                OTHER_COURIER.supplierId(), OTHER_COURIER.vehicleId()));
        final List<DeliveryDto> transferred = courierWorkApiService.findDeliveries(deliveryIds);
        courierWorkApiService.transferToCourier(new CourierTransferDto(deliveryIds, OTHER_COURIER.supplierId(),
                null, null));

        assertThat(transferred).extracting(DeliveryDto::supplierId).containsExactly(OTHER_COURIER.supplierId());
        assertThat(transferred).extracting(DeliveryDto::vehicleId).containsExactly(OTHER_COURIER.vehicleId());
        assertThat(courierWorkApiService.findDeliveries(deliveryIds)).extracting(DeliveryDto::supplierId)
                .containsOnlyNulls();
    }
}
