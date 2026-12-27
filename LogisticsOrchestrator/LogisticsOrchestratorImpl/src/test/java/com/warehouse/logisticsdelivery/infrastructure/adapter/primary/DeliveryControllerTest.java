package com.warehouse.logisticsdelivery.infrastructure.adapter.primary;

import com.warehouse.commonassets.identificator.ShipmentId;
import com.warehouse.commonassets.identificator.SupplierId;
import com.warehouse.commonassets.identificator.VehicleId;
import com.warehouse.logisticsdelivery.application.port.primary.DeliveryHistoryPort;
import com.warehouse.logisticsdelivery.application.port.primary.DeliveryPort;
import com.warehouse.logisticsdelivery.domain.model.Delivery;
import com.warehouse.logisticsdelivery.infrastructure.adapter.primary.api.DeliveryCollectionResponseDto;
import com.warehouse.logisticsdelivery.infrastructure.adapter.primary.api.DeliveryResponseDto;
import com.warehouse.logisticsdelivery.infrastructure.adapter.primary.mapper.DeliveryRequestMapper;
import com.warehouse.logisticsdelivery.infrastructure.adapter.primary.mapper.DeliveryResponseMapper;
import org.junit.jupiter.api.Test;

import java.util.List;

import static com.warehouse.logisticsdelivery.DeliveryFixture.shipmentDelivery;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class DeliveryControllerTest {

    private final DeliveryPort deliveryPort = mock(DeliveryPort.class);

    private final DeliveryController controller = new DeliveryController(deliveryPort, mock(DeliveryHistoryPort.class),
            new DeliveryResponseMapper(3), new DeliveryRequestMapper());

    @Test
    void shouldListDeliveriesCollectedByCourier() {
        final Delivery delivery = shipmentDelivery(new ShipmentId(10L));
        delivery.assignSupplier(new SupplierId(3L), new VehicleId(8L));
        delivery.collectBy(new SupplierId(4L), new VehicleId(9L));
        when(deliveryPort.findDeliveriesCollectedBy(new SupplierId(4L), 0, 25)).thenReturn(List.of(delivery.snapshot()));

        final List<DeliveryResponseDto> response = controller.findRecent(0, 25, null, null, 4L);

        assertThat(response).hasSize(1);
        assertThat(response.getFirst().supplierId()).isEqualTo("3");
        assertThat(response.getFirst().collectedBy()).isEqualTo(new DeliveryCollectionResponseDto("4", "9",
                delivery.getCollectedBy().collectedAt()));
    }

    @Test
    void shouldReturnNoCollectionForDeliveryThatWasNotCollected() {
        when(deliveryPort.findRecentDeliveries(0, 25))
                .thenReturn(List.of(shipmentDelivery(new ShipmentId(10L)).snapshot()));

        assertThat(controller.findRecent(0, 25, null, null, null).getFirst().collectedBy()).isNull();
    }
}
