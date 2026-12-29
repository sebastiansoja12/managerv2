package com.warehouse.delivery.application.port.primary;

import java.util.List;

import com.warehouse.commonassets.identificator.DeliveryId;
import com.warehouse.delivery.application.port.primary.result.DeliveryHistoryEntry;
import com.warehouse.delivery.domain.event.DeliveryChanged;

public interface DeliveryHistoryPort {

    void record(final DeliveryChanged event);

    List<DeliveryHistoryEntry> findHistory(final DeliveryId deliveryId);
}
