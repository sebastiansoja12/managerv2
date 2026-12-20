package com.warehouse.deliveryhandover.domain.vo;

import com.warehouse.commonassets.enumeration.HandoverPlace;
import com.warehouse.deliveryhandover.domain.enumeration.HandoverFailureReason;

import java.util.Optional;

public record ReceiverPolicy(boolean handoverToken,
                             boolean allowNeighbourDelivery,
                             boolean allowSafePlaceDelivery) {

    public static ReceiverPolicy none() {
        return new ReceiverPolicy(false, false, false);
    }

    public Optional<HandoverFailureReason> refusalReason(final HandoverPlace handoverPlace) {
        return switch (handoverPlace) {
            case RECIPIENT -> Optional.empty();
            case NEIGHBOUR -> allowNeighbourDelivery
                    ? Optional.empty()
                    : Optional.of(HandoverFailureReason.NEIGHBOUR_DELIVERY_NOT_ALLOWED);
            case SAFE_PLACE -> allowSafePlaceDelivery
                    ? Optional.empty()
                    : Optional.of(HandoverFailureReason.SAFE_PLACE_DELIVERY_NOT_ALLOWED);
        };
    }

    public boolean requiresHandoverToken(final HandoverPlace handoverPlace) {
        return handoverToken && handoverPlace == HandoverPlace.RECIPIENT;
    }
}
