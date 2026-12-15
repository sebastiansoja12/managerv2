package com.warehouse.deliverymissed.domain.model;

import java.time.Instant;

import com.warehouse.commonassets.enumeration.SuggestedDeliveryAction;
import com.warehouse.commonassets.identificator.ShipmentId;
import com.warehouse.deliverymissed.domain.enumeration.DeliveryInstruction;
import com.warehouse.deliverymissed.domain.vo.DeliveryAttemptNumber;
import com.warehouse.deliverymissed.domain.vo.DeliveryMissedDetailId;
import com.warehouse.deliverymissed.domain.vo.DeliveryMissedInstruction;
import com.warehouse.deliverymissed.domain.vo.DeliveryMissedState;
import com.warehouse.deliverymissed.domain.vo.IncidentReport;

public class DeliveryMissed {

    private static final int MAX_DELIVERY_ATTEMPTS = 3;

    private final DeliveryMissedState state;

    private DeliveryMissed(final DeliveryMissedState state) {
        this.state = state;
    }

    static DeliveryMissed register(final DeliveryMissedDetailId deliveryMissedDetailId,
                                   final ShipmentId shipmentId,
                                   final DeliveryAttemptNumber previousAttempts,
                                   final DeliveryMissedInstruction instruction,
                                   final Instant registeredAt) {
        return new DeliveryMissed(new DeliveryMissedState(deliveryMissedDetailId, shipmentId, previousAttempts.next(),
                instruction.deliveryInstruction(), new IncidentReport(instruction.instruction()), registeredAt,
                instruction.proposedDate(), registeredAt));
    }

    public SuggestedDeliveryAction suggestedAction() {
        if (state.deliveryInstruction() == DeliveryInstruction.NEW_ADDRESS) {
            return SuggestedDeliveryAction.REDIRECT_TO_NEW_ADDRESS;
        }
        if (state.newProposedDate() != null) {
            return SuggestedDeliveryAction.RESCHEDULE;
        }
        if (state.deliveryAttemptNumber().reached(MAX_DELIVERY_ATTEMPTS)) {
            return SuggestedDeliveryAction.RETURN_TO_SENDER;
        }
        if (state.deliveryInstruction() == DeliveryInstruction.NO_CONFIRMATION) {
            return SuggestedDeliveryAction.CONTACT_RECIPIENT;
        }
        return SuggestedDeliveryAction.RETRY_NEXT_DAY;
    }

    public DeliveryMissedState state() {
        return state;
    }
}
