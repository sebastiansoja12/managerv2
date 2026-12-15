package com.warehouse.deliverymissed.domain.service;

import java.util.List;

import com.warehouse.deliverymissed.domain.model.DeliveryMissed;
import com.warehouse.deliverymissed.domain.vo.DeliveryMissedResponseDetails;

public class SuggestedActionDetermineServiceImpl implements SuggestedActionDetermineService {

    @Override
    public List<DeliveryMissedResponseDetails> determineSuggestedActions(final List<DeliveryMissed> deliveryMisses) {
        return deliveryMisses.stream()
                .map(deliveryMissed -> new DeliveryMissedResponseDetails(deliveryMissed.state().shipmentId(),
                        deliveryMissed.suggestedAction(), deliveryMissed.state().deliveryAttemptNumber(),
                        deliveryMissed.state().newProposedDate()))
                .toList();
    }
}
