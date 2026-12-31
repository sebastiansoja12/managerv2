package com.warehouse.delivery.infrastructure.adapter.primary.kafka;

import static com.warehouse.delivery.domain.model.DeliveryFixture.*;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

import java.time.Clock;
import java.util.stream.Stream;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

import com.warehouse.delivery.api.event.DeliveryModifiedIntegrationEvent;
import com.warehouse.delivery.application.port.primary.DeliveryReadModelPortImpl;
import com.warehouse.delivery.application.port.secondary.DeliveryReadModelRepository;
import com.warehouse.delivery.application.port.secondary.DeliveryRepository;
import com.warehouse.delivery.domain.model.Delivery;
import com.warehouse.delivery.domain.vo.DeliveryReadModelSnapshot;
import com.warehouse.delivery.infrastructure.adapter.primary.mapper.DeliveryReadModelEventMapper;
import com.warehouse.delivery.infrastructure.adapter.secondary.mapper.DeliveryEventDataMapper;
import com.warehouse.eventoutbox.application.port.secondary.DomainEventPublisher;

class DeliveryReadModelEventListenerTest {

    private final DeliveryReadModelRepository repository = mock(DeliveryReadModelRepository.class);
    private final DeliveryReadModelEventListener listener = new DeliveryReadModelEventListener(
            new DeliveryReadModelPortImpl(mock(DeliveryRepository.class), repository,
                    mock(DomainEventPublisher.class), Clock.systemUTC()),
            new DeliveryReadModelEventMapper());

    static Stream<Delivery> deliveries() {
        final Delivery assigned = failedDelivery();
        assigned.assignCourier(COURIER);
        return Stream.of(shipmentDelivery(), palletDelivery(), assigned, closedDelivery(), canceledDelivery());
    }

    @ParameterizedTest
    @MethodSource("deliveries")
    void shouldSyncReadModelFromEvent(final Delivery delivery) {
        listener.handle(new DeliveryModifiedIntegrationEvent(
                new DeliveryEventDataMapper().map(delivery.snapshot()), REQUESTED_AT));

        verify(repository).sync(new DeliveryReadModelSnapshot(delivery.snapshot(), REQUESTED_AT));
    }
}
