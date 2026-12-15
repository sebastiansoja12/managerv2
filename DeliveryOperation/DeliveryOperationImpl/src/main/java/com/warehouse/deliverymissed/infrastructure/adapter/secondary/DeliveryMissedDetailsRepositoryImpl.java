package com.warehouse.deliverymissed.infrastructure.adapter.secondary;

import com.warehouse.commonassets.identificator.ShipmentId;
import com.warehouse.deliverymissed.application.port.secondary.DeliveryMissedDetailsRepository;
import com.warehouse.deliverymissed.domain.vo.DeliveryAttemptNumber;

public class DeliveryMissedDetailsRepositoryImpl implements DeliveryMissedDetailsRepository {

    private final DeliveryMissedDetailsReadRepository deliveryMissedDetailsReadRepository;

    public DeliveryMissedDetailsRepositoryImpl(
            final DeliveryMissedDetailsReadRepository deliveryMissedDetailsReadRepository) {
        this.deliveryMissedDetailsReadRepository = deliveryMissedDetailsReadRepository;
    }

    @Override
    public DeliveryAttemptNumber countAttempts(final ShipmentId shipmentId) {
        return new DeliveryAttemptNumber(deliveryMissedDetailsReadRepository.countByShipmentId(shipmentId));
    }
}
