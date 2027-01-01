package com.warehouse.deliverynetwork.infrastructure.adapter.secondary;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.util.List;

import org.junit.jupiter.api.Test;

import com.warehouse.commonassets.enumeration.delivery.DeliveryMethod;
import com.warehouse.commonassets.enumeration.delivery.DeliveryStatus;
import com.warehouse.commonassets.enumeration.delivery.DeliveryTargetType;
import com.warehouse.commonassets.enumeration.delivery.PickupMethod;
import com.warehouse.commonassets.identificator.DeliveryId;
import com.warehouse.commonassets.identificator.DepartmentId;
import com.warehouse.commonassets.identificator.ShipmentId;
import com.warehouse.commonassets.identificator.TrackingNumber;
import com.warehouse.delivery.api.DeliveryApiService;
import com.warehouse.delivery.api.dto.DeliveryDto;
import com.warehouse.delivery.api.dto.DeliveryRouteDto;
import com.warehouse.delivery.api.dto.DeliveryTargetDto;
import com.warehouse.deliverynetwork.domain.vo.ShipmentDepartments;
import com.warehouse.shipment.infrastructure.ShipmentApiService;
import com.warehouse.shipment.infrastructure.dto.ShipmentTrackingDto;

class DeliveryTargetDepartmentsServiceAdapterTest {

    private static final TrackingNumber TRACKING_NUMBER = new TrackingNumber("TRK-001");
    private static final ShipmentId SHIPMENT_ID = new ShipmentId(10L);
    private static final DepartmentId ORIGIN = new DepartmentId(1L);
    private static final DepartmentId DESTINATION = new DepartmentId(2L);

    private final ShipmentApiService shipmentApiService = mock(ShipmentApiService.class);
    private final DeliveryApiService deliveryApiService = mock(DeliveryApiService.class);
    private final DeliveryTargetDepartmentsServiceAdapter adapter =
            new DeliveryTargetDepartmentsServiceAdapter(shipmentApiService, deliveryApiService);

    @Test
    void shouldReturnDepartmentsOfLatestDelivery() {
        final DeliveryTargetDto target = new DeliveryTargetDto(DeliveryTargetType.SHIPMENT, "10");
        when(shipmentApiService.getShipmentTracking(TRACKING_NUMBER)).thenReturn(
                new ShipmentTrackingDto(SHIPMENT_ID, "TRK-001", null, null, null, null, null, List.of()));
        when(deliveryApiService.getLatestDelivery(target)).thenReturn(new DeliveryDto(new DeliveryId("delivery-1"),
                target, DeliveryStatus.CREATED, null,
                new DeliveryRouteDto(ORIGIN, PickupMethod.DEPARTMENT, null, DESTINATION, DeliveryMethod.COURIER, null),
                ORIGIN, null, null, null, null, null, List.of()));

        assertThat(adapter.getShipmentDepartments(TRACKING_NUMBER))
                .isEqualTo(new ShipmentDepartments(SHIPMENT_ID, TRACKING_NUMBER, ORIGIN, DESTINATION));
    }
}
