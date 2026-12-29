package com.warehouse.delivery.domain.vo;

import com.warehouse.commonassets.identificator.DeliveryId;
import com.warehouse.delivery.domain.enumeration.DeliveryRelationType;

import java.time.LocalDateTime;

public record DeliveryRelation(DeliveryId earlierDeliveryId,
                               DeliveryId laterDeliveryId,
                               DeliveryRelationType type,
                               LocalDateTime createdAt) {

    public boolean connects(final DeliveryId earlier, final DeliveryId later, final DeliveryRelationType relationType) {
        return this.earlierDeliveryId.equals(earlier) && this.laterDeliveryId.equals(later)
                && this.type == relationType;
    }
}
