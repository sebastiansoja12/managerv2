package com.warehouse.deliverymissed.domain.service;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.time.Clock;
import java.time.Instant;
import java.util.List;

import org.junit.jupiter.api.Test;

import com.warehouse.commonassets.enumeration.SuggestedDeliveryAction;
import com.warehouse.commonassets.identificator.ShipmentId;
import com.warehouse.deliverymissed.domain.enumeration.DeliveryInstruction;
import com.warehouse.deliverymissed.domain.model.DeliveryMissed;
import com.warehouse.deliverymissed.domain.model.DeliveryMissedFactory;
import com.warehouse.deliverymissed.domain.vo.DeliveryAttemptNumber;
import com.warehouse.deliverymissed.domain.vo.DeliveryMissedInstruction;
import com.warehouse.deliverymissed.domain.vo.DeliveryMissedResponseDetails;

class SuggestedActionDetermineServiceImplTest {

    private static final ShipmentId SHIPMENT_ID = new ShipmentId(1L);
    private static final Instant PROPOSED_DATE = Instant.parse("2027-01-10T10:00:00Z");

    private final DeliveryMissedFactory deliveryMissedFactory = new DeliveryMissedFactory(Clock.systemUTC());
    private final SuggestedActionDetermineServiceImpl suggestedActionDetermineService =
            new SuggestedActionDetermineServiceImpl();

    @Test
    void shouldRedirectWhenRecipientGaveNewAddress() {
        final DeliveryMissed deliveryMissed = deliveryMissed(0, DeliveryInstruction.NEW_ADDRESS, PROPOSED_DATE);

        final List<DeliveryMissedResponseDetails> details =
                suggestedActionDetermineService.determineSuggestedActions(List.of(deliveryMissed));

        assertEquals(List.of(new DeliveryMissedResponseDetails(SHIPMENT_ID,
                SuggestedDeliveryAction.REDIRECT_TO_NEW_ADDRESS, new DeliveryAttemptNumber(1), PROPOSED_DATE)), details);
    }

    @Test
    void shouldRescheduleWhenRecipientProposedDate() {
        final DeliveryMissed deliveryMissed = deliveryMissed(2, DeliveryInstruction.NO_DELIVERY, PROPOSED_DATE);

        final List<DeliveryMissedResponseDetails> details =
                suggestedActionDetermineService.determineSuggestedActions(List.of(deliveryMissed));

        assertEquals(List.of(new DeliveryMissedResponseDetails(SHIPMENT_ID, SuggestedDeliveryAction.RESCHEDULE,
                new DeliveryAttemptNumber(3), PROPOSED_DATE)), details);
    }

    @Test
    void shouldReturnToSenderWhenThirdAttemptFailed() {
        final DeliveryMissed deliveryMissed = deliveryMissed(2, DeliveryInstruction.NO_CONFIRMATION, null);

        final List<DeliveryMissedResponseDetails> details =
                suggestedActionDetermineService.determineSuggestedActions(List.of(deliveryMissed));

        assertEquals(List.of(new DeliveryMissedResponseDetails(SHIPMENT_ID, SuggestedDeliveryAction.RETURN_TO_SENDER,
                new DeliveryAttemptNumber(3), null)), details);
    }

    @Test
    void shouldContactRecipientWhenDeliveryWasNotConfirmed() {
        final DeliveryMissed deliveryMissed = deliveryMissed(1, DeliveryInstruction.NO_CONFIRMATION, null);

        final List<DeliveryMissedResponseDetails> details =
                suggestedActionDetermineService.determineSuggestedActions(List.of(deliveryMissed));

        assertEquals(List.of(new DeliveryMissedResponseDetails(SHIPMENT_ID, SuggestedDeliveryAction.CONTACT_RECIPIENT,
                new DeliveryAttemptNumber(2), null)), details);
    }

    @Test
    void shouldRetryNextDayWhenRecipientGaveNoInstruction() {
        final DeliveryMissed deliveryMissed = deliveryMissed(1, DeliveryInstruction.NO_DELIVERY, null);

        final List<DeliveryMissedResponseDetails> details =
                suggestedActionDetermineService.determineSuggestedActions(List.of(deliveryMissed));

        assertEquals(List.of(new DeliveryMissedResponseDetails(SHIPMENT_ID, SuggestedDeliveryAction.RETRY_NEXT_DAY,
                new DeliveryAttemptNumber(2), null)), details);
    }

    private DeliveryMissed deliveryMissed(final int previousAttempts, final DeliveryInstruction deliveryInstruction,
                                          final Instant proposedDate) {
        return deliveryMissedFactory.create(SHIPMENT_ID, new DeliveryAttemptNumber(previousAttempts),
                new DeliveryMissedInstruction(deliveryInstruction, "", SHIPMENT_ID, proposedDate));
    }
}
