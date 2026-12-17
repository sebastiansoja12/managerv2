package com.warehouse.logisticsdelivery.application.port.secondary;

import com.warehouse.commonassets.identificator.DeliveryId;
import com.warehouse.logisticsdelivery.application.port.primary.result.DeliveryHistoryEntry;
import com.warehouse.logisticsdelivery.domain.enumeration.DeliveryHistoryEventType;

import java.time.Instant;
import java.util.List;

public interface DeliveryHistoryRepository {

    void save(final DeliveryHistoryEntry entry);

    boolean exists(final DeliveryId deliveryId, final DeliveryHistoryEventType eventType, final Instant occurredAt);

    List<DeliveryHistoryEntry> findByDeliveryId(final DeliveryId deliveryId);
}
