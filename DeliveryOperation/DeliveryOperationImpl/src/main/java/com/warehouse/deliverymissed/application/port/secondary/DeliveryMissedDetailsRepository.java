package com.warehouse.deliverymissed.application.port.secondary;

import com.warehouse.commonassets.identificator.ShipmentId;
import com.warehouse.deliverymissed.domain.model.DeliveryMissed;
import com.warehouse.deliverymissed.domain.vo.DeliveryAttemptNumber;

import java.time.Instant;
import java.util.List;

public interface DeliveryMissedDetailsRepository {

    DeliveryAttemptNumber countAttemptsBefore(final ShipmentId shipmentId, final Instant before);

    boolean exists(final ShipmentId shipmentId, final DeliveryAttemptNumber deliveryAttemptNumber);

    void saveAll(final List<DeliveryMissed> deliveryMisses);

    DeliveryAttemptNumber countAttempts(final ShipmentId shipmentId);
}
