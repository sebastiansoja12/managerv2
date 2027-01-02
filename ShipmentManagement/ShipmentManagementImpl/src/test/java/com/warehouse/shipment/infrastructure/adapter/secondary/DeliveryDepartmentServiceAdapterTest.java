package com.warehouse.shipment.infrastructure.adapter.secondary;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;

import com.warehouse.commonassets.enumeration.delivery.DeliveryMethod;
import com.warehouse.commonassets.enumeration.delivery.DeliveryStatus;
import com.warehouse.commonassets.enumeration.delivery.DeliveryTargetType;
import com.warehouse.commonassets.enumeration.delivery.PickupMethod;
import com.warehouse.commonassets.identificator.DeliveryId;
import com.warehouse.commonassets.identificator.DepartmentId;
import com.warehouse.commonassets.identificator.ShipmentId;
import com.warehouse.delivery.api.DeliveryApiService;
import com.warehouse.delivery.api.dto.DeliveryDto;
import com.warehouse.delivery.api.dto.DeliveryRouteDto;
import com.warehouse.delivery.api.dto.DeliveryTargetDto;

class DeliveryDepartmentServiceAdapterTest {

    private static final ShipmentId SHIPMENT_ID = new ShipmentId(10L);
    private static final DeliveryTargetDto TARGET = new DeliveryTargetDto(DeliveryTargetType.SHIPMENT, "10");
    private static final DepartmentId ORIGIN = new DepartmentId(1L);
    private static final DepartmentId DESTINATION = new DepartmentId(2L);

    private final DeliveryApiService deliveryApiService = mock(DeliveryApiService.class);
    private final DeliveryDepartmentServiceAdapter adapter = new DeliveryDepartmentServiceAdapter(deliveryApiService);

    @Test
    void shouldReturnDepartmentsOfLatestDelivery() {
        when(deliveryApiService.findLatestDelivery(TARGET)).thenReturn(Optional.of(delivery(ORIGIN)));

        assertThat(adapter.findOriginDepartmentId(SHIPMENT_ID)).contains(ORIGIN);
        assertThat(adapter.findDestinationDepartmentId(SHIPMENT_ID)).contains(DESTINATION);
    }

    @Test
    void shouldReturnNoOriginDepartmentWhenDeliveryDoesNotKnowIt() {
        when(deliveryApiService.findLatestDelivery(TARGET)).thenReturn(Optional.of(delivery(null)));

        assertThat(adapter.findOriginDepartmentId(SHIPMENT_ID)).isEmpty();
    }

    @Test
    void shouldReturnNoDepartmentsWhenShipmentHasNoDelivery() {
        when(deliveryApiService.findLatestDelivery(TARGET)).thenReturn(Optional.empty());

        assertThat(adapter.findOriginDepartmentId(SHIPMENT_ID)).isEmpty();
        assertThat(adapter.findDestinationDepartmentId(SHIPMENT_ID)).isEmpty();
    }

    private DeliveryDto delivery(final DepartmentId originDepartmentId) {
        return new DeliveryDto(new DeliveryId("delivery-1"), TARGET, DeliveryStatus.CLOSED, null,
                new DeliveryRouteDto(originDepartmentId, PickupMethod.DEPARTMENT, null, DESTINATION,
                        DeliveryMethod.COURIER, null),
                DESTINATION, null, null, null, null, null, List.of());
    }
}
