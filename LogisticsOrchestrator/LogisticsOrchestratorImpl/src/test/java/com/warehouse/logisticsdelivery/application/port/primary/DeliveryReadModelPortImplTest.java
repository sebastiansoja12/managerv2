package com.warehouse.logisticsdelivery.application.port.primary;

import com.warehouse.eventoutbox.application.port.secondary.DomainEventPublisher;
import com.warehouse.commonassets.identificator.ShipmentId;
import com.warehouse.logisticsdelivery.application.port.secondary.DeliveryReadModelRepository;
import com.warehouse.logisticsdelivery.application.port.secondary.DeliveryRepository;
import com.warehouse.logisticsdelivery.domain.event.DeliveryReadModelRebuilt;
import com.warehouse.logisticsdelivery.domain.model.Delivery;
import com.warehouse.logisticsdelivery.domain.vo.DeliveryReadModelSnapshot;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import static com.warehouse.logisticsdelivery.DeliveryFixture.shipmentDelivery;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

class DeliveryReadModelPortImplTest {

    private DeliveryRepository deliveryRepository;
    private DeliveryReadModelRepository deliveryReadModelRepository;
    private DomainEventPublisher domainEventPublisher;
    private DeliveryReadModelPortImpl deliveryReadModelPort;

    @BeforeEach
    void setUp() {
        this.deliveryRepository = mock(DeliveryRepository.class);
        this.deliveryReadModelRepository = mock(DeliveryReadModelRepository.class);
        this.domainEventPublisher = mock(DomainEventPublisher.class);
        this.deliveryReadModelPort = new DeliveryReadModelPortImpl(this.deliveryRepository,
                this.deliveryReadModelRepository, this.domainEventPublisher);
    }

    @Test
    void shouldRebuildReadModelForDeliveriesCreatedInDateRange() {
        final Delivery firstDelivery = shipmentDelivery(new ShipmentId(10L));
        final Delivery secondDelivery = shipmentDelivery(new ShipmentId(11L));
        when(this.deliveryRepository.findAllCreatedBetween(LocalDateTime.of(2026, 10, 1, 0, 0),
                LocalDateTime.of(2026, 10, 21, 0, 0))).thenReturn(List.of(firstDelivery, secondDelivery));

        final int rebuilt = this.deliveryReadModelPort.syncReadModels(LocalDate.of(2026, 10, 1),
                LocalDate.of(2026, 10, 20));

        assertThat(rebuilt).isEqualTo(2);
        final ArgumentCaptor<DeliveryReadModelSnapshot> synced =
                ArgumentCaptor.forClass(DeliveryReadModelSnapshot.class);
        verify(this.deliveryReadModelRepository, times(2)).sync(synced.capture());
        assertThat(synced.getAllValues()).extracting(DeliveryReadModelSnapshot::deliveryId)
                .containsExactly(firstDelivery.getDeliveryId(), secondDelivery.getDeliveryId());
        final ArgumentCaptor<DeliveryReadModelRebuilt> rebuiltEvents =
                ArgumentCaptor.forClass(DeliveryReadModelRebuilt.class);
        verify(this.domainEventPublisher, times(2)).publish(rebuiltEvents.capture());
        assertThat(rebuiltEvents.getAllValues()).extracting(DeliveryReadModelRebuilt::getSnapshot)
                .containsExactly(firstDelivery.snapshot(), secondDelivery.snapshot());
    }

    @Test
    void shouldSyncReadModelFromEventSnapshot() {
        final DeliveryReadModelSnapshot snapshot = new DeliveryReadModelSnapshot(
                shipmentDelivery(new ShipmentId(10L)).snapshot(), Instant.now());

        this.deliveryReadModelPort.sync(snapshot);

        verify(this.deliveryReadModelRepository).sync(snapshot);
        verifyNoInteractions(this.deliveryRepository);
    }
}
