package com.warehouse.deliveryhandover.domain.model;

import com.warehouse.commonassets.identificator.ProcessId;
import com.warehouse.deliveryhandover.domain.enumeration.HandoverFailureReason;
import com.warehouse.deliveryhandover.domain.enumeration.HandoverTokenCheck;
import com.warehouse.deliveryhandover.domain.exception.EmptyDeliveryHandoverException;
import com.warehouse.deliveryhandover.domain.vo.HandoverRequirements;
import com.warehouse.deliveryhandover.domain.vo.HandoverShipment;
import com.warehouse.deliveryhandover.domain.vo.RecipientConfirmation;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

public class DeliveryHandover {

    private final ProcessId processId;

    private final Set<HandoverShipment> shipments;

    private final RecipientConfirmation recipientConfirmation;

    private final boolean registeredOffline;

    public DeliveryHandover(final ProcessId processId,
                            final List<HandoverShipment> shipments,
                            final RecipientConfirmation recipientConfirmation,
                            final boolean registeredOffline) {
        if (shipments == null || shipments.isEmpty()) {
            throw new EmptyDeliveryHandoverException("Handover request must contain at least one tracking number");
        }
        this.processId = processId;
        this.shipments = new LinkedHashSet<>(shipments);
        this.recipientConfirmation = recipientConfirmation;
        this.registeredOffline = registeredOffline;
    }

    public Optional<HandoverFailureReason> refusalReason(final HandoverShipment shipment,
                                                         final HandoverRequirements requirements) {
        final Optional<HandoverFailureReason> placeRefusal =
                requirements.receiverPolicy().refusalReason(recipientConfirmation.handoverPlace());
        if (placeRefusal.isPresent()) {
            return placeRefusal;
        }
        if (recipientConfirmation.leftInSafePlace()) {
            return recipientConfirmation.hasHandoverNote()
                    ? Optional.empty()
                    : Optional.of(HandoverFailureReason.MISSING_SAFE_PLACE_DESCRIPTION);
        }
        if (recipientConfirmation.handedToNeighbour() && !recipientConfirmation.signed()) {
            return Optional.of(HandoverFailureReason.MISSING_NEIGHBOUR_SIGNATURE);
        }
        if (requirements.recipientSignature() && !recipientConfirmation.signed()) {
            return Optional.of(HandoverFailureReason.MISSING_SIGNATURE);
        }
        if (requirements.proofOfDelivery() && !requiresHandoverToken(requirements) && !recipientConfirmation.signed()) {
            return Optional.of(HandoverFailureReason.MISSING_PROOF_OF_DELIVERY);
        }
        if (recipientConfirmation.signed() && !recipientConfirmation.hasRecipientName()) {
            return Optional.of(HandoverFailureReason.MISSING_RECIPIENT_NAME);
        }
        return Optional.empty();
    }

    public Optional<HandoverFailureReason> refusalReason(final HandoverTokenCheck check) {
        return switch (check) {
            case NOT_REQUIRED, CONFIRMED -> Optional.empty();
            case NOT_ISSUED, UNAVAILABLE -> missingSignature();
            case CODE_REQUIRED -> refusedCode(HandoverFailureReason.CODE_REQUIRED);
            case INVALID -> refusedCode(HandoverFailureReason.CODE_INVALID);
            case EXPIRED -> refusedCode(HandoverFailureReason.CODE_EXPIRED);
            case LOCKED -> refusedCode(HandoverFailureReason.CODE_LOCKED);
            case REFUSED -> refusedCode(HandoverFailureReason.CODE_NOT_CHECKED);
        };
    }

    public boolean requiresHandoverToken(final HandoverRequirements requirements) {
        return requirements.receiverPolicy().requiresHandoverToken(recipientConfirmation.handoverPlace());
    }

    public ProcessId processId() {
        return processId;
    }

    public Set<HandoverShipment> shipments() {
        return shipments;
    }

    public RecipientConfirmation recipientConfirmation() {
        return recipientConfirmation;
    }

    public boolean registeredOffline() {
        return registeredOffline;
    }

    public boolean signedOffline() {
        return registeredOffline && recipientConfirmation.signed();
    }

    private Optional<HandoverFailureReason> refusedCode(final HandoverFailureReason reason) {
        return registeredOffline ? missingSignature() : Optional.of(reason);
    }

    private Optional<HandoverFailureReason> missingSignature() {
        return recipientConfirmation.signed()
                ? Optional.empty()
                : Optional.of(HandoverFailureReason.MISSING_SIGNATURE_WITHOUT_CODE);
    }
}
