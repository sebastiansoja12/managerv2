package com.warehouse.logistics.infrastructure.adapter.secondary;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.springframework.transaction.support.TransactionOperations;

import com.warehouse.commonassets.enumeration.delivery.DeliveryMethod;
import com.warehouse.commonassets.enumeration.delivery.DeliveryStatus;
import com.warehouse.commonassets.enumeration.delivery.DeliveryTargetType;
import com.warehouse.commonassets.enumeration.delivery.PickupMethod;
import com.warehouse.commonassets.identificator.DeliveryId;
import com.warehouse.commonassets.identificator.DepartmentId;
import com.warehouse.commonassets.identificator.ShipmentId;
import com.warehouse.commonassets.identificator.SupplierId;
import com.warehouse.commonassets.identificator.TrackingNumber;
import com.warehouse.commonassets.identificator.VehicleId;
import com.warehouse.delivery.api.DeliveryApiService;
import com.warehouse.delivery.api.dto.DeliveryDto;
import com.warehouse.delivery.api.dto.DeliveryRouteDto;
import com.warehouse.delivery.api.dto.DeliveryTargetDto;
import com.warehouse.delivery.api.event.DeliveryTargetCollectedIntegrationEvent;
import com.warehouse.eventoutbox.integration.model.IntegrationEvent;
import com.warehouse.logistics.application.port.secondary.CollectShipmentDeliveryRequest;
import com.warehouse.logistics.domain.vo.ShipmentCourierAssignment;
import com.warehouse.shipment.infrastructure.ShipmentLogisticsApiService;

class DeliveryTargetServiceAdapterTest {

    private static final TrackingNumber TRACKING_NUMBER = new TrackingNumber("TRK-001");
    private static final ShipmentId SHIPMENT_ID = new ShipmentId(10L);
    private static final SupplierId COURIER = new SupplierId(3L);
    private static final DepartmentId ORIGIN = new DepartmentId(1L);
    private static final DepartmentId DESTINATION = new DepartmentId(2L);
    private static final DeliveryTargetDto TARGET = new DeliveryTargetDto(DeliveryTargetType.SHIPMENT, "10");

    private final List<IntegrationEvent> published = new ArrayList<>();
    private final DeliveryApiService deliveryApiService = mock(DeliveryApiService.class);
    private final ShipmentLogisticsApiService shipmentLogisticsApiService = mock(ShipmentLogisticsApiService.class);
    private final DeliveryTargetServiceAdapter adapter = new DeliveryTargetServiceAdapter(deliveryApiService,
            shipmentLogisticsApiService, this.published::add, TransactionOperations.withoutTransaction());

    @Test
    void shouldReturnCourierAssignmentOfLatestDelivery() {
        when(deliveryApiService.getLatestDelivery(TARGET)).thenReturn(delivery(COURIER));

        assertThat(adapter.getCourierAssignment(SHIPMENT_ID))
                .isEqualTo(new ShipmentCourierAssignment(SHIPMENT_ID, COURIER, ORIGIN, DESTINATION));
    }

    @Test
    void shouldFindCourierAssignedToActiveDelivery() {
        when(shipmentLogisticsApiService.findShipmentId(TRACKING_NUMBER)).thenReturn(Optional.of(SHIPMENT_ID));
        when(deliveryApiService.findActiveDelivery(TARGET)).thenReturn(Optional.of(delivery(COURIER)));

        assertThat(adapter.findAssignedCourier(TRACKING_NUMBER)).contains(COURIER);
    }

    @Test
    void shouldFindNoCourierWhenDeliveryHasNone() {
        when(shipmentLogisticsApiService.findShipmentId(TRACKING_NUMBER)).thenReturn(Optional.of(SHIPMENT_ID));
        when(deliveryApiService.findActiveDelivery(TARGET)).thenReturn(Optional.of(delivery(null)));

        assertThat(adapter.findAssignedCourier(TRACKING_NUMBER)).isEmpty();
    }

    @Test
    void shouldFindNoCourierWhenShipmentIsUnknown() {
        when(shipmentLogisticsApiService.findShipmentId(TRACKING_NUMBER)).thenReturn(Optional.empty());

        assertThat(adapter.findAssignedCourier(TRACKING_NUMBER)).isEmpty();
        verifyNoInteractions(deliveryApiService);
    }

    @Test
    void shouldFindNoCourierWhenShipmentHasNoActiveDelivery() {
        when(shipmentLogisticsApiService.findShipmentId(TRACKING_NUMBER)).thenReturn(Optional.of(SHIPMENT_ID));
        when(deliveryApiService.findActiveDelivery(TARGET)).thenReturn(Optional.empty());

        assertThat(adapter.findAssignedCourier(TRACKING_NUMBER)).isEmpty();
    }

    @Test
    void shouldOnlyRequestCollection() {
        adapter.collectShipmentDelivery(new CollectShipmentDeliveryRequest(SHIPMENT_ID, COURIER, new VehicleId(4L)));

        assertThat(this.published).hasSize(1).first()
                .isInstanceOfSatisfying(DeliveryTargetCollectedIntegrationEvent.class, request -> {
                    assertThat(request.target()).isEqualTo(TARGET);
                    assertThat(request.supplierId()).isEqualTo(COURIER);
                    assertThat(request.vehicleId()).isEqualTo(new VehicleId(4L));
                });
        verifyNoInteractions(deliveryApiService);
    }

    private static DeliveryDto delivery(final SupplierId supplierId) {
        return new DeliveryDto(new DeliveryId("delivery-1"), TARGET, DeliveryStatus.CREATED, null,
                new DeliveryRouteDto(ORIGIN, PickupMethod.DEPARTMENT, null, DESTINATION, DeliveryMethod.COURIER, null),
                ORIGIN, supplierId, null, null, null, null, List.of());
    }
}
