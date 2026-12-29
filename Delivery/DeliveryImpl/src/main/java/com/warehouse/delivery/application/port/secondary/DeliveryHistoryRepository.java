package com.warehouse.delivery.application.port.secondary;

import java.time.Instant;
import java.util.List;

import com.warehouse.commonassets.identificator.DeliveryId;
import com.warehouse.commonassets.identificator.UserId;
import com.warehouse.delivery.application.port.primary.result.DeliveryHistoryEntry;
import com.warehouse.delivery.domain.enumeration.DeliveryHistoryEventType;
import com.warehouse.delivery.domain.vo.DeliverySnapshot;

public interface DeliveryHistoryRepository {

    void save(final DeliveryHistoryEventType eventType, final DeliverySnapshot delivery, final UserId userId,
              final Instant occurredAt);

    List<DeliveryHistoryEntry> findByDeliveryId(final DeliveryId deliveryId);
}
