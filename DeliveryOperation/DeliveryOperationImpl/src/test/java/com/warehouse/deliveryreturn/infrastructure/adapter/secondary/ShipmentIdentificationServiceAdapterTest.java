package com.warehouse.deliveryreturn.infrastructure.adapter.secondary;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;


import org.junit.jupiter.api.Test;

import com.warehouse.commonassets.enumeration.ShipmentStatus;
import com.warehouse.commonassets.identificator.ShipmentId;
import com.warehouse.commonassets.identificator.TrackingNumber;
import com.warehouse.deliveryreturn.domain.vo.ReturnShipmentIdentity;
import com.warehouse.shipment.infrastructure.ShipmentApiService;
import com.warehouse.shipment.infrastructure.dto.ShipmentDetailsDto;

class ShipmentIdentificationServiceAdapterTest {

    private static final TrackingNumber RETURN_TRACKING_NUMBER = new TrackingNumber("RET-77");
    private static final ShipmentId RETURN_SHIPMENT_ID = new ShipmentId(77L);
    private static final ShipmentId ORIGINAL_SHIPMENT_ID = new ShipmentId(1L);

    private final ShipmentApiService shipmentApiService = mock(ShipmentApiService.class);
    private final ShipmentIdentificationServiceAdapter adapter =
            new ShipmentIdentificationServiceAdapter(shipmentApiService);

    @Test
    void shouldIdentifyReturnShipmentWithItsOriginalShipment() {
        when(shipmentApiService.getShipment(RETURN_TRACKING_NUMBER)).thenReturn(details(ORIGINAL_SHIPMENT_ID));

        assertThat(adapter.identifyReturnShipment(RETURN_TRACKING_NUMBER))
                .contains(new ReturnShipmentIdentity(ORIGINAL_SHIPMENT_ID, RETURN_SHIPMENT_ID));
    }

    @Test
    void shouldNotIdentifyShipmentThatIsNotAReturnShipment() {
        when(shipmentApiService.getShipment(RETURN_TRACKING_NUMBER)).thenReturn(details(null));

        assertThat(adapter.identifyReturnShipment(RETURN_TRACKING_NUMBER)).isEmpty();
    }

    @Test
    void shouldNotIdentifyUnknownTrackingNumber() {
        when(shipmentApiService.getShipment(RETURN_TRACKING_NUMBER))
                .thenThrow(new IllegalStateException("Shipment not found"));

        assertThat(adapter.identifyReturnShipment(RETURN_TRACKING_NUMBER)).isEmpty();
    }

    private ShipmentDetailsDto details(final ShipmentId relatedShipmentId) {
        return new ShipmentDetailsDto(RETURN_SHIPMENT_ID, ShipmentStatus.PLANNED, relatedShipmentId, null);
    }
}
