package com.warehouse.logistics.application.port.primary;

import static org.junit.jupiter.api.Assertions.assertEquals;
import com.warehouse.commonassets.enumeration.HandoverPlace;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import com.warehouse.commonassets.identificator.ProcessId;
import com.warehouse.commonassets.identificator.ShipmentId;
import com.warehouse.commonassets.identificator.TrackingNumber;
import com.warehouse.logistics.application.port.primary.command.ShipmentHandoverRequest;
import com.warehouse.logistics.application.port.primary.result.ShipmentHandoverDetail;
import com.warehouse.logistics.application.port.primary.result.ShipmentHandoverResponse;
import com.warehouse.logistics.application.port.secondary.DeliveryHandoverServicePort;
import com.warehouse.logistics.domain.enumeration.HandoverType;
import com.warehouse.logistics.domain.vo.HandoverCode;
import com.warehouse.logistics.domain.vo.HandoverShipment;

class ShipmentHandoverPortImplTest {

    private static final TrackingNumber HANDED_OVER = new TrackingNumber("TRK-001");
    private static final TrackingNumber REJECTED = new TrackingNumber("TRK-002");

    private final DeliveryHandoverServicePort deliveryHandoverServicePort = mock(DeliveryHandoverServicePort.class);

    private final ShipmentHandoverPortImpl shipmentHandoverPort =
            new ShipmentHandoverPortImpl(deliveryHandoverServicePort);

    @Test
    void shouldReturnHandoverResultWithoutWaitingForDeliveryCompletion() {
        final ShipmentHandoverRequest request = new ShipmentHandoverRequest(
                new ProcessId(UUID.fromString("5a0b7c1d-2e3f-4a5b-8c6d-7e8f9a0b1c2d")),
                List.of(new HandoverShipment(HANDED_OVER, new HandoverCode("123456"), HandoverType.SCANNED),
                        new HandoverShipment(REJECTED, null, HandoverType.MANUAL)),
                "Jan Kowalski", "<svg/>", false, HandoverPlace.RECIPIENT, null);
        final ShipmentHandoverResponse response = new ShipmentHandoverResponse(List.of(
                new ShipmentHandoverDetail(HANDED_OVER, new ShipmentId(100L), true, null, null),
                new ShipmentHandoverDetail(REJECTED, null, false, null, "Shipment cannot be handed over from status DELIVERY")),
                true);
        when(deliveryHandoverServicePort.handOver(request)).thenReturn(response);

        assertEquals(response, shipmentHandoverPort.handOver(request));
        assertFalse(response.allHandedOver());
    }
}
