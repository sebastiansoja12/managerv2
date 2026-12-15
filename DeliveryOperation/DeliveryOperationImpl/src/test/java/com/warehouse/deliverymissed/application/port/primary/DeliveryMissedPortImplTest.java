package com.warehouse.deliverymissed.application.port.primary;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import com.warehouse.commonassets.enumeration.SuggestedDeliveryAction;
import com.warehouse.commonassets.identificator.DeliveryId;
import com.warehouse.commonassets.identificator.ProcessId;
import com.warehouse.commonassets.identificator.ShipmentId;
import com.warehouse.commonassets.identificator.TrackingNumber;
import com.warehouse.deliverymissed.application.port.primary.command.DeliveryMissedRequest;
import com.warehouse.deliverymissed.application.port.primary.result.DeliveryMissedResponse;
import com.warehouse.deliverymissed.application.port.secondary.DeliveryInstructionServicePort;
import com.warehouse.deliverymissed.application.port.secondary.DeliveryMissedDetailsRepository;
import com.warehouse.deliverymissed.application.port.secondary.ShipmentIdentificationServicePort;
import com.warehouse.deliverymissed.domain.exception.ShipmentNotIdentifiedException;
import com.warehouse.deliverymissed.domain.model.DeliveryMissedFactory;
import com.warehouse.deliverymissed.domain.service.SuggestedActionDetermineServiceImpl;
import com.warehouse.deliverymissed.domain.vo.DeliveryAttemptNumber;
import com.warehouse.deliverymissed.domain.vo.DeliveryMissedResponseDetails;

class DeliveryMissedPortImplTest {

    private static final TrackingNumber TRACKING_NUMBER = new TrackingNumber("TRK-MISSED-1");
    private static final ShipmentId SHIPMENT_ID = new ShipmentId(1L);
    private static final DeliveryId DELIVERY_ID = new DeliveryId("DLV-MISSED-1");
    private static final ProcessId PROCESS_ID = new ProcessId(UUID.randomUUID());

    private final ShipmentIdentificationServicePort shipmentIdentificationServicePort =
            mock(ShipmentIdentificationServicePort.class);
    private final DeliveryInstructionServicePort deliveryInstructionServicePort = mock(DeliveryInstructionServicePort.class);
    private final DeliveryMissedDetailsRepository deliveryMissedDetailsRepository =
            mock(DeliveryMissedDetailsRepository.class);
    private final DeliveryMissedPortImpl deliveryMissedPort = new DeliveryMissedPortImpl(
            shipmentIdentificationServicePort, deliveryInstructionServicePort, deliveryMissedDetailsRepository,
            new DeliveryMissedFactory(), new SuggestedActionDetermineServiceImpl());

    @Test
    void shouldProcessMissedDeliveryWhenShipmentHasNoDeliveryInstruction() {
        when(shipmentIdentificationServicePort.findShipmentId(PROCESS_ID, TRACKING_NUMBER)).thenReturn(Optional.of(SHIPMENT_ID));
        when(deliveryInstructionServicePort.getDeliveryInstructions(PROCESS_ID, List.of(SHIPMENT_ID))).thenReturn(Map.of());
        when(deliveryMissedDetailsRepository.countAttempts(SHIPMENT_ID)).thenReturn(new DeliveryAttemptNumber(0));

        final DeliveryMissedResponse response = deliveryMissedPort.process(request());

        assertEquals(new DeliveryMissedResponse(List.of(new DeliveryMissedResponseDetails(SHIPMENT_ID,
                SuggestedDeliveryAction.RETRY_NEXT_DAY, new DeliveryAttemptNumber(1), null)), null), response);
        verify(deliveryMissedDetailsRepository).countAttempts(SHIPMENT_ID);
    }

    @Test
    void shouldRejectMissedDeliveryOfUnknownShipment() {
        when(shipmentIdentificationServicePort.findShipmentId(PROCESS_ID, TRACKING_NUMBER)).thenReturn(Optional.empty());

        assertThrows(ShipmentNotIdentifiedException.class, () -> deliveryMissedPort.process(request()));

        verifyNoInteractions(deliveryInstructionServicePort, deliveryMissedDetailsRepository);
    }

    private static DeliveryMissedRequest request() {
        return new DeliveryMissedRequest(PROCESS_ID, DELIVERY_ID, Set.of(TRACKING_NUMBER), null);
    }
}
