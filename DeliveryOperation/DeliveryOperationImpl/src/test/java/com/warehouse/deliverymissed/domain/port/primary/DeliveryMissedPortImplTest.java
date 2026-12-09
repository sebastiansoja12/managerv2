package com.warehouse.deliverymissed.domain.port.primary;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.util.Map;
import java.util.Optional;
import java.util.Set;

import org.junit.jupiter.api.Test;

import com.warehouse.commonassets.identificator.ShipmentId;
import com.warehouse.commonassets.identificator.TrackingNumber;
import com.warehouse.deliverymissed.domain.exception.ShipmentNotIdentifiedException;
import com.warehouse.deliverymissed.domain.model.DeliveryMissedDetails;
import com.warehouse.deliverymissed.domain.model.DeliveryMissedRequest;
import com.warehouse.deliverymissed.domain.port.secondary.DeliveryInstructionServicePort;
import com.warehouse.deliverymissed.domain.port.secondary.ShipmentIdentificationServicePort;
import com.warehouse.deliverymissed.domain.service.DeliveryMissedService;
import com.warehouse.deliverymissed.domain.service.SuggestedActionDetermineService;
import com.warehouse.deliverymissed.domain.vo.DeliveryAttemptNumber;
import com.warehouse.deliverymissed.infrastructure.adapter.secondary.entity.id.DeliveryMissedDetailId;

class DeliveryMissedPortImplTest {

    private static final TrackingNumber TRACKING_NUMBER = new TrackingNumber("TRK-MISSED-1");

    private final DeliveryMissedService deliveryMissedService = mock(DeliveryMissedService.class);
    private final DeliveryInstructionServicePort deliveryInstructionServicePort = mock(DeliveryInstructionServicePort.class);
    private final SuggestedActionDetermineService suggestedActionDetermineService = mock(SuggestedActionDetermineService.class);
    private final ShipmentIdentificationServicePort shipmentIdentificationServicePort =
            mock(ShipmentIdentificationServicePort.class);

    private final DeliveryMissedPortImpl deliveryMissedPort = new DeliveryMissedPortImpl(deliveryMissedService,
            deliveryInstructionServicePort, suggestedActionDetermineService, shipmentIdentificationServicePort);

    @Test
    void shouldProcessMissedDeliveryWhenShipmentHasNoDeliveryInstruction() {
        when(shipmentIdentificationServicePort.findShipmentId(TRACKING_NUMBER)).thenReturn(Optional.of(new ShipmentId(1L)));
        when(deliveryInstructionServicePort.getDeliveryInstruction(any())).thenReturn(Map.of());
        when(deliveryMissedService.countDeliveryAttempts(new ShipmentId(1L))).thenReturn(new DeliveryAttemptNumber(0));
        when(deliveryMissedService.nextId()).thenReturn(new DeliveryMissedDetailId(10L));

        assertDoesNotThrow(() -> deliveryMissedPort.process(request()));
    }

    @Test
    void shouldRejectMissedDeliveryOfUnknownShipment() {
        when(shipmentIdentificationServicePort.findShipmentId(TRACKING_NUMBER)).thenReturn(Optional.empty());

        assertThrows(ShipmentNotIdentifiedException.class, () -> deliveryMissedPort.process(request()));
    }

    private static DeliveryMissedRequest request() {
        return new DeliveryMissedRequest(null,
                Set.of(DeliveryMissedDetails.builder().trackingNumber(TRACKING_NUMBER).build()), null);
    }
}
