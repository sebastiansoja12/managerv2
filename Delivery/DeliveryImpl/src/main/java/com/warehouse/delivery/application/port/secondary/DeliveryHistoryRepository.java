package com.warehouse.delivery.application.port.secondary;

import java.time.Instant;
import java.util.List;

import com.warehouse.commonassets.identificator.DeliveryId;
import com.warehouse.delivery.application.port.primary.result.DeliveryHistoryEntry;
import com.warehouse.delivery.domain.enumeration.DeliveryHistoryEventType;

public interface DeliveryHistoryRepository {

    void save(final DeliveryHistoryEntry entry);

    boolean exists(final DeliveryId deliveryId, final DeliveryHistoryEventType eventType, final Instant occurredAt);

    List<DeliveryHistoryEntry> findByDeliveryId(final DeliveryId deliveryId);
}
