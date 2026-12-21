package com.warehouse.deliverymissed.domain.service;

import java.util.List;

import com.warehouse.deliverymissed.domain.model.DeliveryMissed;
import com.warehouse.deliverymissed.domain.vo.DeliveryMissedResponseDetails;

public interface SuggestedActionDetermineService {
    List<DeliveryMissedResponseDetails> determineSuggestedActions(final List<DeliveryMissed> deliveryMisses);
}
