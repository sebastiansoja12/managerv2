package com.warehouse.logistics.infrastructure.adapter.secondary;

import com.warehouse.logistics.application.port.primary.command.LogisticsRequest;
import com.warehouse.logistics.application.port.primary.result.LogisticsResponse;
import com.warehouse.logistics.domain.enumeration.DeliverySaveStatus;
import com.warehouse.logistics.domain.enumeration.UpdateStatus;
import com.warehouse.logistics.domain.vo.DeliveryTarget;
import com.warehouse.commonassets.enumeration.DeliveryStatus;
import com.warehouse.commonassets.enumeration.ProcessType;
import com.warehouse.commonassets.identificator.DeliveryId;
import com.warehouse.commonassets.identificator.DepartmentId;
import com.warehouse.commonassets.identificator.ShipmentId;
import com.warehouse.commonassets.identificator.SupplierId;
import com.warehouse.commonassets.identificator.TrackingNumber;
import com.warehouse.commonassets.identificator.UserId;
import com.warehouse.commonassets.identificator.VehicleId;
import com.warehouse.delivery.api.event.DeliveryTargetCollectedIntegrationEvent;
import com.warehouse.eventoutbox.integration.model.IntegrationEvent;
import com.warehouse.logistics.application.port.secondary.CollectShipmentDeliveryRequest;
import com.warehouse.logisticsdelivery.api.DeliveryApiService;
import com.warehouse.logisticsdelivery.api.dto.DeliveryAttemptRequestDto;
import com.warehouse.logisticsdelivery.api.dto.DeliveryAttemptResultDto;
import com.warehouse.logisticsdelivery.api.dto.DeliveryTargetDto;
import com.warehouse.logisticsdelivery.api.dto.ShipmentDeliveryDto;
import com.warehouse.shipment.infrastructure.ShipmentLogisticsApiService;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.transaction.support.TransactionOperations;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

class DeliveryServiceAdapterTest {

    private static final TrackingNumber TRACKING_NUMBER = new TrackingNumber("TRK-001");

    private final List<IntegrationEvent> published = new ArrayList<>();

    @Test
    void shouldFindCourierAssignedToActiveDelivery() {
        final DeliveryApiService deliveryApiService = mock(DeliveryApiService.class);
        final ShipmentLogisticsApiService shipmentApiService = mock(ShipmentLogisticsApiService.class);
        when(shipmentApiService.findShipmentId(TRACKING_NUMBER)).thenReturn(Optional.of(new ShipmentId(10L)));
        when(deliveryApiService.findActiveShipmentDelivery(new ShipmentId(10L))).thenReturn(Optional.of(
                new ShipmentDeliveryDto(new DeliveryId("delivery-1"), new ShipmentId(10L), null, null, null,
                        new SupplierId(3L))));

        assertThat(adapter(deliveryApiService, shipmentApiService)
                .findAssignedCourier(TRACKING_NUMBER)).contains(new SupplierId(3L));
    }

    @Test
    void shouldFindNoCourierWhenShipmentIsUnknown() {
        final DeliveryApiService deliveryApiService = mock(DeliveryApiService.class);
        final ShipmentLogisticsApiService shipmentApiService = mock(ShipmentLogisticsApiService.class);
        when(shipmentApiService.findShipmentId(TRACKING_NUMBER)).thenReturn(Optional.empty());

        assertThat(adapter(deliveryApiService, shipmentApiService)
                .findAssignedCourier(TRACKING_NUMBER)).isEmpty();
        verifyNoInteractions(deliveryApiService);
    }

    @Test
    void shouldFindNoCourierWhenShipmentHasNoActiveDelivery() {
        final DeliveryApiService deliveryApiService = mock(DeliveryApiService.class);
        final ShipmentLogisticsApiService shipmentApiService = mock(ShipmentLogisticsApiService.class);
        when(shipmentApiService.findShipmentId(TRACKING_NUMBER)).thenReturn(Optional.of(new ShipmentId(10L)));
        when(deliveryApiService.findActiveShipmentDelivery(new ShipmentId(10L))).thenReturn(Optional.empty());

        assertThat(adapter(deliveryApiService, shipmentApiService)
                .findAssignedCourier(TRACKING_NUMBER)).isEmpty();
    }

    @Test
    void shouldRecordReturnAttemptThroughDeliveryApi() {
        final DeliveryApiService deliveryApiService = mock(DeliveryApiService.class);
        final DeliveryServiceAdapter adapter = adapter(deliveryApiService,
                mock(ShipmentLogisticsApiService.class));
        final DeliveryTargetDto target = new DeliveryTargetDto(DeliveryTargetDto.TargetType.SHIPMENT, "10");
        when(deliveryApiService.recordAttempt(any())).thenReturn(
                new DeliveryAttemptResultDto(new DeliveryId("delivery-1"), new ShipmentId(10L), target));
        final LogisticsRequest request = LogisticsRequest.builder()
                .shipmentId(new ShipmentId(10L))
                .deliveryStatus(DeliveryStatus.RETURN)
                .processType(ProcessType.RETURN)
                .build();

        final LogisticsResponse response = adapter.recordAttempt(request, new UserId(42L), new DepartmentId(7L));

        final ArgumentCaptor<DeliveryAttemptRequestDto> attemptRequest =
                ArgumentCaptor.forClass(DeliveryAttemptRequestDto.class);
        verify(deliveryApiService).recordAttempt(attemptRequest.capture());
        assertThat(attemptRequest.getValue().target()).isEqualTo(target);
        assertThat(attemptRequest.getValue().deliveryType()).isEqualTo(DeliveryAttemptRequestDto.DeliveryType.OUTBOUND);
        assertThat(attemptRequest.getValue().deliveryStatus()).isEqualTo(DeliveryStatus.RETURN);
        assertThat(attemptRequest.getValue().userId()).isEqualTo(new UserId(42L));
        assertThat(attemptRequest.getValue().departmentId()).isEqualTo(new DepartmentId(7L));
        assertThat(response.getDeliveryId()).isEqualTo(new DeliveryId("delivery-1"));
        assertThat(response.getShipmentId()).isEqualTo(new ShipmentId(10L));
        assertThat(response.getUpdateStatus()).isEqualTo(UpdateStatus.OK);
        assertThat(response.getDeliverySaveStatus()).isEqualTo(DeliverySaveStatus.SAVED);
        assertThat(response.getTarget()).isEqualTo(DeliveryTarget.shipment(new ShipmentId(10L)));
    }

    @Test
    void shouldRequestCollectionEvenWhenPreviousDeliveryRefusesIt() {
        final DeliveryApiService deliveryApiService = mock(DeliveryApiService.class);
        doThrow(new IllegalStateException("Delivery cannot be modified"))
                .when(deliveryApiService).collectShipmentDelivery(any());
        final DeliveryServiceAdapter adapter = adapter(deliveryApiService, mock(ShipmentLogisticsApiService.class));

        assertThatThrownBy(() -> adapter.collectShipmentDelivery(new CollectShipmentDeliveryRequest(
                new ShipmentId(10L), new SupplierId(3L), new VehicleId(4L)))).isInstanceOf(IllegalStateException.class);

        assertThat(this.published).hasSize(1).first()
                .isInstanceOfSatisfying(DeliveryTargetCollectedIntegrationEvent.class, request -> {
                    assertThat(request.target().id()).isEqualTo("10");
                    assertThat(request.supplierId()).isEqualTo(new SupplierId(3L));
                    assertThat(request.vehicleId()).isEqualTo(new VehicleId(4L));
                });
    }

    private DeliveryServiceAdapter adapter(final DeliveryApiService deliveryApiService,
                                           final ShipmentLogisticsApiService shipmentApiService) {
        return new DeliveryServiceAdapter(deliveryApiService, shipmentApiService, this.published::add,
                TransactionOperations.withoutTransaction());
    }
}
