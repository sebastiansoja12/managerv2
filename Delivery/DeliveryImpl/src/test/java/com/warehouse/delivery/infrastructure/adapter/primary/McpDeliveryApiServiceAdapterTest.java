package com.warehouse.delivery.infrastructure.adapter.primary;

import static com.warehouse.delivery.domain.model.DeliveryFixture.*;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;

import com.warehouse.commonassets.enumeration.delivery.DeliveryAttemptResult;
import com.warehouse.commonassets.enumeration.delivery.DeliveryCancelReason;
import com.warehouse.commonassets.enumeration.delivery.DeliveryMethod;
import com.warehouse.commonassets.enumeration.delivery.DeliveryStatus;
import com.warehouse.commonassets.enumeration.delivery.PickupMethod;
import com.warehouse.delivery.api.McpDeliveryApiService;
import com.warehouse.delivery.api.dto.DeliveryConditionsDto;
import com.warehouse.delivery.api.dto.DeliveryDto;
import com.warehouse.delivery.api.dto.DeliveryPlanDto;
import com.warehouse.delivery.api.dto.DeliveryRouteDto;
import com.warehouse.delivery.application.port.primary.DeliveryPortImpl;
import com.warehouse.delivery.application.port.secondary.DeliveryRelationRepository;
import com.warehouse.delivery.application.port.secondary.DeliveryRepository;
import com.warehouse.delivery.application.service.DeliveryChangeService;
import com.warehouse.delivery.application.service.DeliveryFinder;
import com.warehouse.delivery.application.service.DeliveryRelationService;
import com.warehouse.delivery.domain.exception.DeliveryModificationException;
import com.warehouse.delivery.domain.model.Delivery;
import com.warehouse.delivery.domain.model.DeliveryFactory;
import com.warehouse.delivery.infrastructure.adapter.primary.mapper.DeliveryApiDtoMapper;
import com.warehouse.eventoutbox.application.port.secondary.DomainEventPublisher;

class McpDeliveryApiServiceAdapterTest {

    private final DeliveryRepository deliveryRepository = mock(DeliveryRepository.class);
    private final DeliveryFinder deliveryFinder = new DeliveryFinder(deliveryRepository);
    private final McpDeliveryApiService mcpDeliveryApiService = new McpDeliveryApiServiceAdapter(
            new DeliveryPortImpl(new DeliveryFactory(Clock.systemUTC()), deliveryFinder,
                    new DeliveryChangeService(deliveryFinder, deliveryRepository, mock(DomainEventPublisher.class)),
                    new DeliveryRelationService(mock(DeliveryRelationRepository.class))),
            new DeliveryApiDtoMapper());

    @Test
    void shouldReturnDelivery() {
        final Delivery delivery = stored(failedDelivery());

        final DeliveryDto found = mcpDeliveryApiService.getDelivery(delivery.deliveryId());

        assertThat(found.deliveryId()).isEqualTo(delivery.deliveryId());
        assertThat(found.steps()).hasSize(2);
    }

    @Test
    void shouldReturnDeliveriesOfDepartment() {
        final Delivery delivery = shipmentDelivery();
        when(deliveryRepository.findByDepartment(ORIGIN, 0, 20)).thenReturn(List.of(delivery));

        assertThat(mcpDeliveryApiService.findDeliveries(ORIGIN, null, 0, 20))
                .extracting(DeliveryDto::deliveryId)
                .containsExactly(delivery.deliveryId());
    }

    @Test
    void shouldAssignAndUnassignCourier() {
        final Delivery delivery = stored(shipmentDelivery());

        mcpDeliveryApiService.assignCourier(delivery.deliveryId(), COURIER.supplierId(), COURIER.vehicleId());
        assertThat(delivery.snapshot().carrier()).isEqualTo(COURIER);

        mcpDeliveryApiService.unassignCourier(delivery.deliveryId());
        assertThat(delivery.snapshot().carrier()).isNull();
    }

    @Test
    void shouldChangePlan() {
        final Delivery delivery = stored(shipmentDelivery());
        final DeliveryRouteDto route = new DeliveryRouteDto(DESTINATION, PickupMethod.DEPARTMENT, null, ORIGIN,
                DeliveryMethod.LOCKER, PICKUP_POINT);
        final DeliveryConditionsDto conditions =
                new DeliveryConditionsDto(true, "Gate 2", LocalDateTime.of(2026, 12, 30, 12, 0));

        mcpDeliveryApiService.changePlan(delivery.deliveryId(), new DeliveryPlanDto(route, conditions));

        final DeliveryDto changed = mcpDeliveryApiService.getDelivery(delivery.deliveryId());
        assertThat(changed.route()).isEqualTo(route);
        assertThat(changed.conditions()).isEqualTo(conditions);
    }

    @Test
    void shouldCommentStepAndCorrectAttemptResult() {
        final Delivery delivery = stored(failedDelivery());

        mcpDeliveryApiService.changeStepComment(delivery.deliveryId(), stepId(delivery, 2), "Nobody home");
        mcpDeliveryApiService.correctAttemptResult(delivery.deliveryId(), stepId(delivery, 2),
                DeliveryAttemptResult.REJECTED);

        assertThat(delivery.snapshot().steps().getLast().comment()).isEqualTo("Nobody home");
        assertThat(delivery.snapshot().steps().getLast().attemptResult()).isEqualTo(DeliveryAttemptResult.REJECTED);
    }

    @Test
    void shouldCancelDelivery() {
        final Delivery delivery = stored(shipmentDelivery());

        mcpDeliveryApiService.cancelDelivery(delivery.deliveryId());

        assertThat(delivery.snapshot().status()).isEqualTo(DeliveryStatus.CANCELED);
        assertThat(delivery.snapshot().cancelReason()).isEqualTo(DeliveryCancelReason.MANUAL);
    }

    @Test
    void shouldRefuseChangeOfFinishedDelivery() {
        final Delivery delivery = stored(closedDelivery());

        assertThatThrownBy(() -> mcpDeliveryApiService.unassignCourier(delivery.deliveryId()))
                .isInstanceOf(DeliveryModificationException.class);

        verify(deliveryRepository, never()).createOrUpdate(any());
    }

    private Delivery stored(final Delivery delivery) {
        when(deliveryRepository.findById(delivery.deliveryId())).thenReturn(Optional.of(delivery));
        return delivery;
    }
}
