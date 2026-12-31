package com.warehouse.delivery.application.port.primary;

import java.util.List;

import com.warehouse.commonassets.identificator.DeliveryId;
import com.warehouse.delivery.application.port.primary.result.DeliveryHistoryEntry;

public interface DeliveryHistoryPort {

    void record(final DeliveryHistoryEntry entry);

    List<DeliveryHistoryEntry> findHistory(final DeliveryId deliveryId);
}
