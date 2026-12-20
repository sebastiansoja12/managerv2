package com.warehouse.logisticsdelivery.infrastructure.adapter.primary.kafka;

import com.warehouse.commonassets.identificator.DepartmentId;
import com.warehouse.commonassets.identificator.ShipmentId;
import com.warehouse.commonassets.identificator.UserId;
import com.warehouse.logisticsdelivery.api.event.DeliveryAcceptedIntegrationEvent;
import com.warehouse.logisticsdelivery.application.port.primary.DeliveryReadModelPort;
import com.warehouse.logisticsdelivery.domain.model.Delivery;
import com.warehouse.logisticsdelivery.domain.vo.DeliveryReadModelSnapshot;
import com.warehouse.logisticsdelivery.infrastructure.adapter.secondary.mapper.DeliveryEventDataMapper;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.time.Instant;

import static com.warehouse.logisticsdelivery.DeliveryFixture.shipmentDelivery;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

class DeliveryReadModelEventListenerTest {

    private final DeliveryReadModelPort deliveryReadModelPort = mock(DeliveryReadModelPort.class);
    private final DeliveryReadModelEventListener listener = new DeliveryReadModelEventListener(deliveryReadModelPort);

    @Test
    void shouldSyncReadModelFromEventSnapshot() {
        final Delivery delivery = shipmentDelivery(new ShipmentId(10L));
        delivery.acceptAtDepartment(new DepartmentId(99L), new UserId(7L));
        final Instant occurredAt = Instant.parse("2026-11-27T10:00:00Z");

        listener.handle(new DeliveryAcceptedIntegrationEvent(
                new DeliveryEventDataMapper().map(delivery.snapshot()), occurredAt));

        final ArgumentCaptor<DeliveryReadModelSnapshot> synced = ArgumentCaptor.forClass(DeliveryReadModelSnapshot.class);
        verify(deliveryReadModelPort).sync(synced.capture());
        assertThat(synced.getValue()).isEqualTo(new DeliveryReadModelSnapshot(delivery.snapshot(), occurredAt));
    }
}
