package com.warehouse.logisticsdelivery.application.port.primary;

import com.warehouse.commonassets.identificator.DeliveryId;
import com.warehouse.logisticsdelivery.application.port.primary.command.CreateDeliveryHistoryEntryCommand;
import com.warehouse.logisticsdelivery.application.port.primary.result.DeliveryHistoryEntry;

import java.util.List;

public interface DeliveryHistoryPort {

    void create(final CreateDeliveryHistoryEntryCommand command);

    List<DeliveryHistoryEntry> findHistory(final DeliveryId deliveryId);
}
