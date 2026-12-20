package com.warehouse.deliverymissed.domain.service;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.time.Clock;
import java.time.Instant;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.ValueSource;

import com.warehouse.commonassets.enumeration.SuggestedDeliveryAction;
import com.warehouse.commonassets.identificator.ShipmentId;
import com.warehouse.commonassets.identificator.TrackingNumber;
import com.warehouse.deliverymissed.domain.enumeration.DeliveryInstruction;
import com.warehouse.deliverymissed.domain.model.DeliveryMissed;
import com.warehouse.deliverymissed.domain.model.DeliveryMissedFactory;
import com.warehouse.deliverymissed.domain.vo.DeliveryAttemptNumber;
import com.warehouse.deliverymissed.domain.vo.DeliveryMissedInstruction;
import com.warehouse.deliverymissed.domain.vo.DeliveryMissedResponseDetails;

class SuggestedActionDetermineServiceImplTest {

    private static final ShipmentId SHIPMENT_ID = new ShipmentId(1L);
    private static final TrackingNumber TRACKING_NUMBER = new TrackingNumber("TRK-MISSED-1");
    private static final Instant PROPOSED_DATE = Instant.parse("2027-01-10T10:00:00Z");

    private final DeliveryMissedFactory deliveryMissedFactory = new DeliveryMissedFactory(Clock.systemUTC());
    private final SuggestedActionDetermineServiceImpl suggestedActionDetermineService =
            new SuggestedActionDetermineServiceImpl();

    @Test
    void shouldRedirectWhenRecipientGaveNewAddress() {
        final DeliveryMissed deliveryMissed = deliveryMissed(0, DeliveryInstruction.NEW_ADDRESS, PROPOSED_DATE);

        final List<DeliveryMissedResponseDetails> details =
                suggestedActionDetermineService.determineSuggestedActions(List.of(deliveryMissed));

        assertEquals(List.of(new DeliveryMissedResponseDetails(SHIPMENT_ID, TRACKING_NUMBER,
                SuggestedDeliveryAction.REDIRECT_TO_NEW_ADDRESS, new DeliveryAttemptNumber(1), 3, PROPOSED_DATE)), details);
    }

    @Test
    void shouldRescheduleWhenRecipientProposedDate() {
        final DeliveryMissed deliveryMissed = deliveryMissed(1, DeliveryInstruction.NO_DELIVERY, PROPOSED_DATE);

        final List<DeliveryMissedResponseDetails> details =
                suggestedActionDetermineService.determineSuggestedActions(List.of(deliveryMissed));

        assertEquals(List.of(new DeliveryMissedResponseDetails(SHIPMENT_ID, TRACKING_NUMBER,
                SuggestedDeliveryAction.RESCHEDULE, new DeliveryAttemptNumber(2), 3, PROPOSED_DATE)), details);
    }

    @ParameterizedTest
    @ValueSource(ints = {1, 2, 3})
    void shouldReturnToSenderOnlyWhenAttemptReachedLimit(final int maxDeliveryAttempts) {
        final DeliveryMissed lastAttempt = deliveryMissed(maxDeliveryAttempts - 1, DeliveryInstruction.NO_DELIVERY,
                null, maxDeliveryAttempts);
        final DeliveryMissed earlierAttempt = deliveryMissed(maxDeliveryAttempts - 1, DeliveryInstruction.NO_DELIVERY,
                null, maxDeliveryAttempts + 1);

        assertEquals(SuggestedDeliveryAction.RETURN_TO_SENDER, lastAttempt.suggestedAction());
        assertEquals(SuggestedDeliveryAction.RETRY_NEXT_DAY, earlierAttempt.suggestedAction());
    }

    @ParameterizedTest
    @EnumSource(DeliveryInstruction.class)
    void shouldReturnToSenderAtLimitEvenWhenRecipientProposedDate(final DeliveryInstruction deliveryInstruction) {
        final DeliveryMissed deliveryMissed = deliveryMissed(2, deliveryInstruction, PROPOSED_DATE);

        assertEquals(SuggestedDeliveryAction.RETURN_TO_SENDER, deliveryMissed.suggestedAction());
    }

    @Test
    void shouldContactRecipientWhenDeliveryWasNotConfirmed() {
        final DeliveryMissed deliveryMissed = deliveryMissed(1, DeliveryInstruction.NO_CONFIRMATION, null);

        final List<DeliveryMissedResponseDetails> details =
                suggestedActionDetermineService.determineSuggestedActions(List.of(deliveryMissed));

        assertEquals(List.of(new DeliveryMissedResponseDetails(SHIPMENT_ID, TRACKING_NUMBER,
                SuggestedDeliveryAction.CONTACT_RECIPIENT, new DeliveryAttemptNumber(2), 3, null)), details);
    }

    @Test
    void shouldRetryNextDayWhenRecipientGaveNoInstruction() {
        final DeliveryMissed deliveryMissed = deliveryMissed(1, DeliveryInstruction.NO_DELIVERY, null);

        final List<DeliveryMissedResponseDetails> details =
                suggestedActionDetermineService.determineSuggestedActions(List.of(deliveryMissed));

        assertEquals(List.of(new DeliveryMissedResponseDetails(SHIPMENT_ID, TRACKING_NUMBER,
                SuggestedDeliveryAction.RETRY_NEXT_DAY, new DeliveryAttemptNumber(2), 3, null)), details);
    }

    private DeliveryMissed deliveryMissed(final int previousAttempts, final DeliveryInstruction deliveryInstruction,
                                          final Instant proposedDate) {
        return deliveryMissed(previousAttempts, deliveryInstruction, proposedDate, 3);
    }

    private DeliveryMissed deliveryMissed(final int previousAttempts, final DeliveryInstruction deliveryInstruction,
                                          final Instant proposedDate, final int maxDeliveryAttempts) {
        return deliveryMissedFactory.create(SHIPMENT_ID, TRACKING_NUMBER, new DeliveryAttemptNumber(previousAttempts),
                new DeliveryMissedInstruction(deliveryInstruction, "", SHIPMENT_ID, proposedDate), maxDeliveryAttempts);
    }
}
