package com.warehouse.deliveryreturn.infrastructure.adapter.secondary;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.junit.jupiter.api.Test;

import com.warehouse.commonassets.enumeration.ShipmentStatus;
import com.warehouse.commonassets.identificator.ShipmentId;
import com.warehouse.commonassets.identificator.TrackingNumber;
import com.warehouse.deliveryreturn.domain.vo.IdentifiedShipment;
import com.warehouse.shipment.infrastructure.ShipmentApiService;
import com.warehouse.shipment.infrastructure.dto.ShipmentDetailsDto;

class ShipmentIdentificationServiceAdapterTest {

    private static final TrackingNumber TRACKING_NUMBER = new TrackingNumber("RET-77");
    private static final ShipmentId SHIPMENT_ID = new ShipmentId(77L);
    private static final ShipmentId SOURCE_SHIPMENT_ID = new ShipmentId(1L);

    private final ShipmentApiService shipmentApiService = mock(ShipmentApiService.class);
    private final ShipmentIdentificationServiceAdapter adapter =
            new ShipmentIdentificationServiceAdapter(shipmentApiService);

    @Test
    void shouldIdentifyShipmentWithItsSourceShipment() {
        whenShipmentExists();
        when(shipmentApiService.findSourceShipment(SHIPMENT_ID)).thenReturn(Optional.of(
                new ShipmentDetailsDto(SOURCE_SHIPMENT_ID, ShipmentStatus.DELIVERY, SHIPMENT_ID, null)));

        assertThat(adapter.identify(new TrackingNumber(" RET-77 ")))
                .contains(new IdentifiedShipment(SHIPMENT_ID, ShipmentStatus.PLANNED, SOURCE_SHIPMENT_ID));
    }

    @Test
    void shouldIdentifyShipmentWithoutSourceShipment() {
        whenShipmentExists();
        when(shipmentApiService.findSourceShipment(SHIPMENT_ID)).thenReturn(Optional.empty());

        assertThat(adapter.identify(TRACKING_NUMBER))
                .contains(new IdentifiedShipment(SHIPMENT_ID, ShipmentStatus.PLANNED, null));
    }

    @Test
    void shouldNotIdentifyUnknownTrackingNumber() {
        when(shipmentApiService.findShipmentIds(List.of(TRACKING_NUMBER))).thenReturn(Map.of());

        assertThat(adapter.identify(TRACKING_NUMBER)).isEmpty();
    }

    @Test
    void shouldNotIdentifyMissingTrackingNumber() {
        assertThat(adapter.identify(null)).isEmpty();
        assertThat(adapter.identify(new TrackingNumber(null))).isEmpty();

        verifyNoInteractions(shipmentApiService);
    }

    @Test
    void shouldNotHideShipmentServiceFailure() {
        final IllegalStateException failure = new IllegalStateException("Database is down");
        when(shipmentApiService.findShipmentIds(List.of(TRACKING_NUMBER))).thenThrow(failure);

        assertThatThrownBy(() -> adapter.identify(TRACKING_NUMBER)).isSameAs(failure);
    }

    private void whenShipmentExists() {
        when(shipmentApiService.findShipmentIds(List.of(TRACKING_NUMBER)))
                .thenReturn(Map.of(TRACKING_NUMBER, SHIPMENT_ID));
        when(shipmentApiService.getShipment(SHIPMENT_ID))
                .thenReturn(new ShipmentDetailsDto(SHIPMENT_ID, ShipmentStatus.PLANNED, null, null));
    }
}
