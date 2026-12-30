package com.warehouse.delivery.infrastructure.adapter.primary.kafka;

import static com.warehouse.delivery.domain.model.DeliveryFixture.*;
import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.params.provider.Arguments.arguments;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

import java.util.stream.Stream;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.ArgumentCaptor;

import com.warehouse.commonassets.identificator.TenantId;
import com.warehouse.delivery.api.event.DeliveryAcceptedIntegrationEvent;
import com.warehouse.delivery.api.event.DeliveryAttemptRecordedIntegrationEvent;
import com.warehouse.delivery.api.event.DeliveryCanceledIntegrationEvent;
import com.warehouse.delivery.api.event.DeliveryChangedIntegrationEvent;
import com.warehouse.delivery.api.event.DeliveryCompletedIntegrationEvent;
import com.warehouse.delivery.api.event.DeliveryCreatedIntegrationEvent;
import com.warehouse.delivery.api.event.DeliveryModifiedIntegrationEvent;
import com.warehouse.delivery.api.event.snapshot.DeliveryEventData;
import com.warehouse.delivery.application.port.primary.DeliveryHistoryPortImpl;
import com.warehouse.delivery.application.port.primary.result.DeliveryHistoryEntry;
import com.warehouse.delivery.application.port.secondary.DeliveryHistoryRepository;
import com.warehouse.delivery.application.port.secondary.DeliveryRepository;
import com.warehouse.delivery.application.service.DeliveryFinder;
import com.warehouse.delivery.domain.enumeration.DeliveryHistoryEventType;
import com.warehouse.delivery.domain.model.Delivery;
import com.warehouse.delivery.domain.vo.DeliverySnapshot;
import com.warehouse.delivery.infrastructure.adapter.primary.mapper.DeliveryHistoryEventMapper;
import com.warehouse.delivery.infrastructure.adapter.secondary.mapper.DeliveryEventDataMapper;

class DeliveryHistoryEventListenerTest {

    private static final DeliverySnapshot DELIVERY = delivery();
    private static final DeliveryEventData DATA = new DeliveryEventDataMapper().map(DELIVERY);

    private final DeliveryHistoryRepository repository = mock(DeliveryHistoryRepository.class);
    private final DeliveryHistoryEventListener listener = new DeliveryHistoryEventListener(
            new DeliveryHistoryPortImpl(new DeliveryFinder(mock(DeliveryRepository.class)), repository),
            new DeliveryHistoryEventMapper());

    static Stream<Arguments> events() {
        return Stream.of(
                arguments(new DeliveryCreatedIntegrationEvent(DATA, REQUESTED_AT), DeliveryHistoryEventType.CREATED),
                arguments(new DeliveryAcceptedIntegrationEvent(DATA, REQUESTED_AT), DeliveryHistoryEventType.MODIFIED),
                arguments(new DeliveryModifiedIntegrationEvent(DATA, REQUESTED_AT), DeliveryHistoryEventType.MODIFIED),
                arguments(new DeliveryAttemptRecordedIntegrationEvent(DATA, REQUESTED_AT),
                        DeliveryHistoryEventType.ATTEMPT_RECORDED),
                arguments(new DeliveryCompletedIntegrationEvent(DATA, REQUESTED_AT),
                        DeliveryHistoryEventType.COMPLETED),
                arguments(new DeliveryCanceledIntegrationEvent(DATA, REQUESTED_AT),
                        DeliveryHistoryEventType.CANCELED));
    }

    @ParameterizedTest
    @MethodSource("events")
    void shouldStoreHistoryEntryFromEvent(final DeliveryChangedIntegrationEvent event,
                                          final DeliveryHistoryEventType expectedType) {
        event.assignTenantContext(new TenantId(1L), USER_ID, ORIGIN);

        listener.handle(event);

        final ArgumentCaptor<DeliveryHistoryEntry> saved = ArgumentCaptor.forClass(DeliveryHistoryEntry.class);
        verify(repository).save(saved.capture());
        assertThat(saved.getValue()).isEqualTo(new DeliveryHistoryEntry(DELIVERY.deliveryId(), expectedType,
                REQUESTED_AT, USER_ID, DELIVERY.status(), DELIVERY.steps().getLast().status(),
                DELIVERY.steps().getLast().attemptResult(), DELIVERY.origin(), DELIVERY.destination(),
                DELIVERY.carrier(), DELIVERY.collectedBy(), DELIVERY.conditions(), DELIVERY.steps().size()));
    }

    private static DeliverySnapshot delivery() {
        final Delivery delivery = failedDelivery();
        delivery.assignCourier(COURIER);
        return delivery.snapshot();
    }
}
