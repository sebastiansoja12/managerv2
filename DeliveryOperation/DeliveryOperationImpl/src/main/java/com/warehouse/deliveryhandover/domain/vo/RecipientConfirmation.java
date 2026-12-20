package com.warehouse.deliveryhandover.domain.vo;

import com.warehouse.commonassets.enumeration.HandoverPlace;

public record RecipientConfirmation(String recipientName, String signature, HandoverPlace handoverPlace,
                                    String handoverNote) {

    public RecipientConfirmation {
        handoverPlace = handoverPlace == null ? HandoverPlace.RECIPIENT : handoverPlace;
    }

    public boolean signed() {
        return signature != null && !signature.isBlank();
    }

    public boolean hasRecipientName() {
        return recipientName != null && !recipientName.isBlank();
    }

    public boolean leftInSafePlace() {
        return handoverPlace == HandoverPlace.SAFE_PLACE;
    }

    public boolean handedToNeighbour() {
        return handoverPlace == HandoverPlace.NEIGHBOUR;
    }

    public boolean hasHandoverNote() {
        return handoverNote != null && !handoverNote.isBlank();
    }

    public String receivedBy() {
        return leftInSafePlace() || !hasRecipientName() ? null : recipientName.strip();
    }

    public String note() {
        return hasHandoverNote() ? handoverNote.strip() : null;
    }
}
