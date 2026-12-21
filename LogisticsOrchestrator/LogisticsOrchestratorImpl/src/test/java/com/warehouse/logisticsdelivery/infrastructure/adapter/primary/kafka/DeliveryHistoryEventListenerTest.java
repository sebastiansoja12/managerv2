package com.warehouse.logisticsdelivery.infrastructure.adapter.primary.kafka;

import com.warehouse.commonassets.identificator.DepartmentId;
import com.warehouse.commonassets.identificator.OperatorId;
import com.warehouse.commonassets.identificator.ShipmentId;
import com.warehouse.logisticsdelivery.api.event.DeliveryAttemptRecordedIntegrationEvent;
import com.warehouse.logisticsdelivery.api.event.DeliveryChangedIntegrationEvent;
import com.warehouse.logisticsdelivery.api.event.DeliveryModifiedIntegrationEvent;
import com.warehouse.logisticsdelivery.application.port.primary.DeliveryHistoryPortImpl;
import com.warehouse.logisticsdelivery.application.port.primary.result.DeliveryHistoryEntry;
import com.warehouse.logisticsdelivery.application.port.secondary.DeliveryHistoryRepository;
import com.warehouse.logisticsdelivery.domain.enumeration.DeliveryHistoryEventType;
import com.warehouse.logisticsdelivery.domain.model.Delivery;
import com.warehouse.logisticsdelivery.infrastructure.adapter.secondary.mapper.DeliveryEventDataMapper;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.time.Instant;

import static com.warehouse.logisticsdelivery.DeliveryFixture.DESTINATION_DEPARTMENT_ID;
import static com.warehouse.logisticsdelivery.DeliveryFixture.USER_ID;
import static com.warehouse.logisticsdelivery.DeliveryFixture.shipmentDelivery;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class DeliveryHistoryEventListenerTest {

    private static final Instant OCCURRED_AT = Instant.parse("2026-10-21T08:00:00Z");

    private final DeliveryHistoryRepository deliveryHistoryRepository = mock(DeliveryHistoryRepository.class);

    private final DeliveryHistoryEventListener listener = new DeliveryHistoryEventListener(
            new DeliveryHistoryPortImpl(deliveryHistoryRepository));

    @Test
    void shouldRecordModifiedDeliveryWithUserFromEvent() {
        final Delivery delivery = shipmentDelivery(new ShipmentId(10L));
        final DeliveryChangedIntegrationEvent event = new DeliveryModifiedIntegrationEvent(
                new DeliveryEventDataMapper().map(delivery.snapshot()), OCCURRED_AT);
        event.assignOperatorContext(OperatorId.of(7L), USER_ID, new DepartmentId(3L));

        listener.handle(event);

        final ArgumentCaptor<DeliveryHistoryEntry> entry = ArgumentCaptor.forClass(DeliveryHistoryEntry.class);
        verify(deliveryHistoryRepository).save(entry.capture());
        assertThat(entry.getValue().deliveryId()).isEqualTo(delivery.getDeliveryId());
        assertThat(entry.getValue().eventType()).isEqualTo(DeliveryHistoryEventType.MODIFIED);
        assertThat(entry.getValue().occurredAt()).isEqualTo(OCCURRED_AT);
        assertThat(entry.getValue().userId()).isEqualTo(USER_ID);
        assertThat(entry.getValue().destinationDepartmentId()).isEqualTo(DESTINATION_DEPARTMENT_ID);
        assertThat(entry.getValue().method()).isEqualTo(delivery.snapshot().method());
        assertThat(entry.getValue().stepCount()).isEqualTo(1);
    }

    @Test
    void shouldRecordAttemptWithoutUser() {
        final Delivery delivery = shipmentDelivery(new ShipmentId(10L));

        listener.handle(new DeliveryAttemptRecordedIntegrationEvent(
                new DeliveryEventDataMapper().map(delivery.snapshot()), OCCURRED_AT));

        final ArgumentCaptor<DeliveryHistoryEntry> entry = ArgumentCaptor.forClass(DeliveryHistoryEntry.class);
        verify(deliveryHistoryRepository).save(entry.capture());
        assertThat(entry.getValue().eventType()).isEqualTo(DeliveryHistoryEventType.ATTEMPT_RECORDED);
        assertThat(entry.getValue().userId()).isNull();
    }

    @Test
    void shouldSkipRedeliveredEvent() {
        final Delivery delivery = shipmentDelivery(new ShipmentId(10L));
        when(deliveryHistoryRepository.exists(delivery.getDeliveryId(), DeliveryHistoryEventType.MODIFIED, OCCURRED_AT))
                .thenReturn(true);

        listener.handle(new DeliveryModifiedIntegrationEvent(
                new DeliveryEventDataMapper().map(delivery.snapshot()), OCCURRED_AT));

        verify(deliveryHistoryRepository, never()).save(any());
    }
}
