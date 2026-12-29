package com.warehouse.delivery.application.port.secondary;

import com.warehouse.commonassets.identificator.DeliveryId;
import com.warehouse.delivery.domain.vo.DeliveryRelation;

import java.util.List;

public interface DeliveryRelationRepository {

    void save(final DeliveryRelation relation);

    List<DeliveryRelation> findByDeliveryId(final DeliveryId deliveryId);
}
