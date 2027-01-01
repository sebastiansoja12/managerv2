package com.warehouse.deliverymissed.application.port.primary;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.mockito.InOrder;

import com.warehouse.commonassets.enumeration.ProcessType;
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
import com.warehouse.deliverymissed.application.port.secondary.ShipmentNotificationServicePort;
import com.warehouse.deliverymissed.application.port.secondary.SupplierConfigurationServicePort;
import com.warehouse.deliverymissed.domain.exception.ShipmentNotIdentifiedException;
import com.warehouse.deliverymissed.domain.model.DeliveryMissed;
import com.warehouse.deliverymissed.domain.model.DeliveryMissedFactory;
import com.warehouse.deliverymissed.domain.service.SuggestedActionDetermineServiceImpl;
import com.warehouse.deliverymissed.domain.vo.DeliveryAttemptNumber;
import com.warehouse.deliverymissed.domain.vo.DeliveryMissedResponseDetails;

class DeliveryMissedPortImplTest {

    private static final TrackingNumber TRACKING_NUMBER = new TrackingNumber("TRK-MISSED-1");
    private static final ShipmentId SHIPMENT_ID = new ShipmentId(1L);
    private static final DeliveryId DELIVERY_ID = new DeliveryId("DLV-MISSED-1");
    private static final ProcessId PROCESS_ID = new ProcessId(UUID.randomUUID());

    private static final Clock CLOCK = Clock.fixed(Instant.parse("2026-12-20T23:30:00Z"), ZoneId.of("Europe/Warsaw"));
    private static final Instant START_OF_TODAY = Instant.parse("2026-12-20T23:00:00Z");

    private final ShipmentIdentificationServicePort shipmentIdentificationServicePort =
            mock(ShipmentIdentificationServicePort.class);
    private final DeliveryInstructionServicePort deliveryInstructionServicePort = mock(DeliveryInstructionServicePort.class);
    private final DeliveryMissedDetailsRepository deliveryMissedDetailsRepository =
            mock(DeliveryMissedDetailsRepository.class);
    private final SupplierConfigurationServicePort supplierConfigurationServicePort =
            mock(SupplierConfigurationServicePort.class);
    private final ShipmentNotificationServicePort shipmentNotificationServicePort =
            mock(ShipmentNotificationServicePort.class);
    private final List<DeliveryMissed> savedAttempts = new ArrayList<>();
    private final DeliveryMissedPortImpl deliveryMissedPort = new DeliveryMissedPortImpl(
            shipmentIdentificationServicePort, deliveryInstructionServicePort, deliveryMissedDetailsRepository,
            new DeliveryMissedFactory(CLOCK), new SuggestedActionDetermineServiceImpl(),
            supplierConfigurationServicePort, shipmentNotificationServicePort, CLOCK);

    @Test
    void shouldSaveFirstAttemptWhenShipmentHasNoDeliveryInstruction() {
        givenAttemptsBeforeToday(0);

        final DeliveryMissedResponse response = deliveryMissedPort.process(request());

        assertEquals(new DeliveryMissedResponse(List.of(new DeliveryMissedResponseDetails(SHIPMENT_ID,
                TRACKING_NUMBER, SuggestedDeliveryAction.RETRY_NEXT_DAY, new DeliveryAttemptNumber(1), 3, null)), null), response);
        final DeliveryMissed saved = savedAttempts().getFirst();
        assertEquals(SHIPMENT_ID, saved.shipmentId());
        assertEquals(new DeliveryAttemptNumber(1), saved.deliveryAttemptNumber());
        assertEquals(CLOCK.instant(), saved.created());
    }

    @Test
    void shouldReturnSameAttemptWithoutSavingWhenReportIsRepeatedTheSameDay() {
        givenAttemptsBeforeToday(0);
        when(deliveryMissedDetailsRepository.exists(SHIPMENT_ID, new DeliveryAttemptNumber(1))).thenReturn(true);

        final DeliveryMissedResponse response = deliveryMissedPort.process(request());

        assertEquals(new DeliveryAttemptNumber(1),
                response.deliveryMissedResponseDetails().getFirst().deliveryAttemptNumber());
        assertEquals(List.of(), savedAttempts());
        verifyNoInteractions(shipmentNotificationServicePort);
    }

    @Test
    void shouldNotifyShipmentAboutNewAttemptAfterItIsSaved() {
        givenAttemptsBeforeToday(0);

        deliveryMissedPort.process(request());

        final InOrder order = inOrder(deliveryMissedDetailsRepository, shipmentNotificationServicePort);
        order.verify(deliveryMissedDetailsRepository).saveAll(anyList());
        order.verify(shipmentNotificationServicePort).notifyDeliveryAttemptFailed(PROCESS_ID, SHIPMENT_ID);
    }

    @Test
    void shouldSaveNextAttemptWhenPreviousOneWasReportedBeforeToday() {
        givenAttemptsBeforeToday(1);

        deliveryMissedPort.process(request());

        final List<DeliveryMissed> saved = savedAttempts();
        assertEquals(1, saved.size());
        assertEquals(new DeliveryAttemptNumber(2), saved.getFirst().deliveryAttemptNumber());
    }

    @Test
    void shouldSuggestReturnWhenAttemptReachedCourierLimit() {
        givenAttemptsBeforeToday(1);
        when(supplierConfigurationServicePort.getMaxDeliveryAttempts(PROCESS_ID, ProcessType.MISS)).thenReturn(2);

        final DeliveryMissedResponse response = deliveryMissedPort.process(request());

        assertEquals(SuggestedDeliveryAction.RETURN_TO_SENDER,
                response.deliveryMissedResponseDetails().getFirst().suggestedAction());
    }

    @Test
    void shouldReachAttemptLimitOnlyWhenAllAttemptsAreUsed() {
        when(supplierConfigurationServicePort.getMaxDeliveryAttempts(PROCESS_ID, ProcessType.OUT_FOR_DELIVERY))
                .thenReturn(2);
        when(deliveryMissedDetailsRepository.countAttempts(SHIPMENT_ID))
                .thenReturn(new DeliveryAttemptNumber(1), new DeliveryAttemptNumber(2));

        assertFalse(deliveryMissedPort.isAttemptLimitReached(PROCESS_ID, SHIPMENT_ID));
        assertTrue(deliveryMissedPort.isAttemptLimitReached(PROCESS_ID, SHIPMENT_ID));
    }

    @Test
    void shouldSaveNothingWhenDeliveryInstructionsCannotBeFetched() {
        when(shipmentIdentificationServicePort.findShipmentId(PROCESS_ID, TRACKING_NUMBER)).thenReturn(Optional.of(SHIPMENT_ID));
        when(deliveryInstructionServicePort.getDeliveryInstructions(any(), any())).thenThrow(new IllegalStateException("Boom"));

        assertThrows(IllegalStateException.class, () -> deliveryMissedPort.process(request()));

        verify(deliveryMissedDetailsRepository, never()).saveAll(anyList());
    }

    @Test
    void shouldRejectMissedDeliveryOfUnknownShipment() {
        when(shipmentIdentificationServicePort.findShipmentId(PROCESS_ID, TRACKING_NUMBER)).thenReturn(Optional.empty());

        assertThrows(ShipmentNotIdentifiedException.class, () -> deliveryMissedPort.process(request()));

        verifyNoInteractions(deliveryInstructionServicePort, deliveryMissedDetailsRepository);
    }

    private void givenAttemptsBeforeToday(final int attempts) {
        when(shipmentIdentificationServicePort.findShipmentId(PROCESS_ID, TRACKING_NUMBER)).thenReturn(Optional.of(SHIPMENT_ID));
        when(deliveryInstructionServicePort.getDeliveryInstructions(PROCESS_ID, List.of(SHIPMENT_ID))).thenReturn(Map.of());
        when(deliveryMissedDetailsRepository.countAttemptsBefore(SHIPMENT_ID, START_OF_TODAY))
                .thenReturn(new DeliveryAttemptNumber(attempts));
        when(supplierConfigurationServicePort.getMaxDeliveryAttempts(PROCESS_ID, ProcessType.MISS)).thenReturn(3);
        doAnswer(invocation -> savedAttempts.addAll(invocation.getArgument(0)))
                .when(deliveryMissedDetailsRepository).saveAll(anyList());
    }

    private List<DeliveryMissed> savedAttempts() {
        verify(deliveryMissedDetailsRepository).saveAll(anyList());
        return savedAttempts;
    }

    private static DeliveryMissedRequest request() {
        return new DeliveryMissedRequest(PROCESS_ID, DELIVERY_ID, Set.of(TRACKING_NUMBER), null);
    }
}
